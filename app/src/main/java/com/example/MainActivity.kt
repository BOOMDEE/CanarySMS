package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.presentation.cloudflare.CloudflareScreen
import com.example.presentation.cloudflare.CloudflareViewModel
import com.example.presentation.dashboard.DashboardScreen
import com.example.presentation.dashboard.DashboardViewModel
import com.example.presentation.logs.LogsScreen
import com.example.presentation.logs.LogsViewModel
import com.example.presentation.settings.SettingsScreen
import com.example.presentation.settings.SettingsViewModel
import com.example.service.GatewayForegroundService
import com.example.ui.theme.CanarySMSTheme

enum class Screen {
    DASHBOARD,
    LOGS,
    CLOUDFLARE,
    SETTINGS
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as CanarySmsApplication).appContainer

        setContent {
            val settingsDataStore = appContainer.settingsDataStore
            val settingsState by settingsDataStore.settingsFlow.collectAsState(
                initial = com.example.data.local.GatewaySettings()
            )

            CanarySMSTheme(
                darkModeOption = settingsState.darkModeOption,
                dynamicColor = settingsState.dynamicColor
            ) {
                MainAppContent(appContainer = appContainer)
            }
        }
    }
}

@Composable
fun MainAppContent(appContainer: com.example.di.AppContainer) {
    val context = LocalContext.current
    var currentScreen by remember { mutableStateOf(Screen.DASHBOARD) }

    // Check runtime permissions
    var hasSmsPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
        )
    }

    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasSmsPermission = permissions[Manifest.permission.SEND_SMS] ?: hasSmsPermission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            hasNotificationPermission = permissions[Manifest.permission.POST_NOTIFICATIONS] ?: hasNotificationPermission
        }
    }

    // ViewModels
    val dashboardViewModel: DashboardViewModel = viewModel(
        factory = DashboardViewModel.Factory(
            context,
            appContainer.settingsDataStore,
            appContainer.messageDao,
            appContainer.httpServer,
            appContainer.simStatusHelper,
            appContainer.smsSenderHelper
        )
    )

    val logsViewModel: LogsViewModel = viewModel(
        factory = LogsViewModel.Factory(
            appContainer.messageDao,
            appContainer.smsSenderHelper
        )
    )

    val cloudflareViewModel: CloudflareViewModel = viewModel(
        factory = CloudflareViewModel.Factory(
            appContainer.settingsDataStore
        )
    )

    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.Factory(
            appContainer.settingsDataStore
        )
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentScreen == Screen.DASHBOARD,
                    onClick = { currentScreen = Screen.DASHBOARD },
                    icon = { Icon(imageVector = Icons.Rounded.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Dashboard") }
                )

                NavigationBarItem(
                    selected = currentScreen == Screen.LOGS,
                    onClick = { currentScreen = Screen.LOGS },
                    icon = { Icon(imageVector = Icons.Rounded.History, contentDescription = "SMS Logs") },
                    label = { Text("Logs") }
                )

                NavigationBarItem(
                    selected = currentScreen == Screen.CLOUDFLARE,
                    onClick = { currentScreen = Screen.CLOUDFLARE },
                    icon = { Icon(imageVector = Icons.Rounded.Cloud, contentDescription = "Cloudflare") },
                    label = { Text("Cloudflare") }
                )

                NavigationBarItem(
                    selected = currentScreen == Screen.SETTINGS,
                    onClick = { currentScreen = Screen.SETTINGS },
                    icon = { Icon(imageVector = Icons.Rounded.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!hasSmsPermission || !hasNotificationPermission) {
                PermissionWarningCard(
                    onGrant = {
                        val perms = mutableListOf(
                            Manifest.permission.SEND_SMS,
                            Manifest.permission.READ_PHONE_STATE
                        )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            perms.add(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        permissionLauncher.launch(perms.toTypedArray())
                    }
                )
            }

            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "ScreenTransition"
            ) { target ->
                when (target) {
                    Screen.DASHBOARD -> DashboardScreen(
                        viewModel = dashboardViewModel,
                        onNavigateToCloudflare = { currentScreen = Screen.CLOUDFLARE },
                        onNavigateToLogs = { currentScreen = Screen.LOGS }
                    )
                    Screen.LOGS -> LogsScreen(
                        viewModel = logsViewModel
                    )
                    Screen.CLOUDFLARE -> CloudflareScreen(
                        viewModel = cloudflareViewModel
                    )
                    Screen.SETTINGS -> SettingsScreen(
                        viewModel = settingsViewModel
                    )
                }
            }
        }
    }
}

@Composable
fun PermissionWarningCard(onGrant: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "SMS & Notification Permission Required",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "CanarySMS needs SEND_SMS permission to dispatch SMS messages and Notification permission for foreground background server.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(onClick = onGrant) {
                Text("Grant Required Permissions")
            }
        }
    }
}
