package com.example.network

import com.example.data.local.SettingsDataStore
import com.example.database.MessageDao
import com.example.database.MessageEntity
import com.example.database.RequestLogDao
import com.example.database.RequestLogEntity
import com.example.domain.usecase.RateLimitResult
import com.example.domain.usecase.RateLimiter
import com.example.domain.usecase.SimStatusHelper
import com.example.domain.usecase.SmsSenderHelper
import com.example.network.model.GatewayStatusResponse
import com.example.network.model.SendSmsRequest
import com.example.network.model.SendSmsResponse
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.gson.gson
import io.ktor.server.application.Application
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.cio.CIO
import io.ktor.server.cio.CIOApplicationEngine
import io.ktor.server.engine.embeddedServer
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.request.header
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID

class KtorHttpServer(
    private val settingsDataStore: SettingsDataStore,
    private val messageDao: MessageDao,
    private val requestLogDao: RequestLogDao,
    private val smsSenderHelper: SmsSenderHelper,
    private val rateLimiter: RateLimiter,
    private val simStatusHelper: SimStatusHelper
) {

    private var server: io.ktor.server.engine.ApplicationEngine? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _isServerRunning = MutableStateFlow(false)
    val isServerRunning: StateFlow<Boolean> = _isServerRunning.asStateFlow()

    private val _serverError = MutableStateFlow<String?>(null)
    val serverError: StateFlow<String?> = _serverError.asStateFlow()

    fun startServer(port: Int = 8080) {
        if (_isServerRunning.value) return

        try {
            _serverError.value = null
            server = embeddedServer(CIO, port = port, host = "0.0.0.0") {
                configurePlugins()
                configureRouting()
            }.start(wait = false)

            _isServerRunning.value = true
        } catch (e: Exception) {
            _isServerRunning.value = false
            _serverError.value = e.localizedMessage ?: "Failed to start HTTP server"
            e.printStackTrace()
        }
    }

    fun stopServer() {
        try {
            server?.stop(1000, 2000)
            server = null
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            _isServerRunning.value = false
        }
    }

    private fun Application.configurePlugins() {
        install(ContentNegotiation) {
            gson {
                setPrettyPrinting()
                disableHtmlEscaping()
            }
        }
        install(CORS) {
            allowMethod(HttpMethod.Options)
            allowMethod(HttpMethod.Post)
            allowMethod(HttpMethod.Get)
            allowHeader(HttpHeaders.ContentType)
            allowHeader(HttpHeaders.Authorization)
            anyHost()
        }
    }

    private fun Application.configureRouting() {
        routing {
            // Root welcome route
            get("/") {
                call.respondText(
                    "CanarySMS Gateway Node - Running\nAPI Endpoint: POST /api/v1/send\nStatus: GET /api/v1/status",
                    io.ktor.http.ContentType.Text.Plain
                )
            }

            // Health / Status endpoint
            get("/api/v1/status") {
                val clientIp = call.request.header("X-Forwarded-For")
                    ?: call.request.header("Remote-Host") ?: "127.0.0.1"
                
                logRequest(clientIp, "/api/v1/status", true, 200)

                val settings = settingsDataStore.getSettings()
                val calendar = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val todayCount = messageDao.getTodayMessageCount(calendar.timeInMillis)
                val simInfo = simStatusHelper.getSimInfo()

                call.respond(
                    HttpStatusCode.OK,
                    GatewayStatusResponse(
                        success = true,
                        status = "ONLINE",
                        todaySmsCount = todayCount,
                        dailyLimit = settings.maxDailyLimit,
                        simStatus = simInfo.carrierName + " (" + simInfo.state + ")"
                    )
                )
            }

            // Send SMS route
            post("/api/v1/send") {
                val clientIp = call.request.header("X-Forwarded-For")
                    ?: call.request.header("Remote-Host") ?: "127.0.0.1"

                val request = try {
                    call.receive<SendSmsRequest>()
                } catch (e: Exception) {
                    logRequest(clientIp, "/api/v1/send", false, 400)
                    call.respond(
                        HttpStatusCode.BadRequest,
                        SendSmsResponse(success = false, error = "Invalid JSON body payload")
                    )
                    return@post
                }

                val settings = settingsDataStore.getSettings()

                // Token check
                val providedToken = request.token
                    ?: call.request.header("Authorization")?.replace("Bearer ", "")
                    ?: call.request.queryParameters["token"]

                if (providedToken.isNullOrEmpty() || providedToken != settings.apiToken) {
                    logRequest(clientIp, "/api/v1/send", false, 401)
                    call.respond(
                        HttpStatusCode.Unauthorized,
                        SendSmsResponse(success = false, error = "Unauthorized: Invalid or missing API token")
                    )
                    return@post
                }

                // Phone and message check
                val phone = request.phone?.trim()
                val message = request.message?.trim()

                if (phone.isNullOrEmpty() || message.isNullOrEmpty()) {
                    logRequest(clientIp, "/api/v1/send", false, 400)
                    call.respond(
                        HttpStatusCode.BadRequest,
                        SendSmsResponse(success = false, error = "Missing required fields: 'phone' and 'message'")
                    )
                    return@post
                }

                // Rate limiting check
                val rateCheck = rateLimiter.checkRateLimit(clientIp, settings.rateLimitPerMinute, settings.maxDailyLimit)
                if (rateCheck is RateLimitResult.Exceeded) {
                    logRequest(clientIp, "/api/v1/send", false, 429)
                    call.respond(
                        HttpStatusCode.TooManyRequests,
                        SendSmsResponse(success = false, error = rateCheck.reason)
                    )
                    return@post
                }

                // Send SMS
                val messageUuid = UUID.randomUUID().toString()
                val smsResult = smsSenderHelper.sendSms(phone, message)

                if (smsResult.isSuccess) {
                    val assignedMsgId = smsResult.getOrDefault(messageUuid)
                    
                    // Log in DB
                    val messageEntity = MessageEntity(
                        phone = phone,
                        content = message,
                        status = "SENT",
                        messageId = assignedMsgId,
                        clientIp = clientIp
                    )
                    messageDao.insertMessage(messageEntity)
                    logRequest(clientIp, "/api/v1/send", true, 200)

                    call.respond(
                        HttpStatusCode.OK,
                        SendSmsResponse(success = true, messageId = assignedMsgId)
                    )
                } else {
                    val errorMsg = smsResult.exceptionOrNull()?.localizedMessage ?: "Failed to dispatch SMS"
                    val messageEntity = MessageEntity(
                        phone = phone,
                        content = message,
                        status = "FAILED",
                        error = errorMsg,
                        messageId = messageUuid,
                        clientIp = clientIp
                    )
                    messageDao.insertMessage(messageEntity)
                    logRequest(clientIp, "/api/v1/send", false, 500)

                    call.respond(
                        HttpStatusCode.InternalServerError,
                        SendSmsResponse(success = false, error = errorMsg)
                    )
                }
            }
        }
    }

    private fun logRequest(clientIp: String, endpoint: String, success: Boolean, statusCode: Int) {
        scope.launch {
            try {
                requestLogDao.insertLog(
                    RequestLogEntity(
                        clientIp = clientIp,
                        endpoint = endpoint,
                        success = success,
                        statusCode = statusCode
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
