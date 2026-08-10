package com.example.di

import android.content.Context
import com.example.data.local.SettingsDataStore
import com.example.database.AppDatabase
import com.example.database.MessageDao
import com.example.database.RequestLogDao
import com.example.domain.usecase.RateLimiter
import com.example.domain.usecase.SimStatusHelper
import com.example.domain.usecase.SmsSenderHelper
import com.example.network.KtorHttpServer

class AppContainer(private val context: Context) {

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(context)
    }

    val messageDao: MessageDao by lazy {
        database.messageDao()
    }

    val requestLogDao: RequestLogDao by lazy {
        database.requestLogDao()
    }

    val settingsDataStore: SettingsDataStore by lazy {
        SettingsDataStore(context)
    }

    val smsSenderHelper: SmsSenderHelper by lazy {
        SmsSenderHelper(context)
    }

    val simStatusHelper: SimStatusHelper by lazy {
        SimStatusHelper(context)
    }

    val rateLimiter: RateLimiter by lazy {
        RateLimiter(messageDao, requestLogDao)
    }

    val httpServer: KtorHttpServer by lazy {
        KtorHttpServer(
            settingsDataStore = settingsDataStore,
            messageDao = messageDao,
            requestLogDao = requestLogDao,
            smsSenderHelper = smsSenderHelper,
            rateLimiter = rateLimiter,
            simStatusHelper = simStatusHelper
        )
    }
}
