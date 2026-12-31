package com.example

import android.Manifest
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.OtpLiaisonScreen
import com.example.ui.theme.OtpLiaisonTheme
import com.example.util.SystemStatusHelper

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.BLACK),
            navigationBarStyle = SystemBarStyle.dark(Color.BLACK),
        )

        if (savedInstanceState == null) {
            handleIncomingIntent(intent)
        }

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val lifecycleOwner = LocalLifecycleOwner.current

            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
                onResult = {
                    viewModel.refreshSystemStatus()
                    viewModel.syncKeepAliveService()
                },
            )

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.refreshSystemStatus()
                        viewModel.syncKeepAliveService()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            OtpLiaisonTheme {
                OtpLiaisonScreen(
                    uiState = uiState,
                    onRequestNotifications = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            SystemStatusHelper.openNotificationSettings(this)
                        }
                    },
                    onOpenBatterySettings = {
                        SystemStatusHelper.openBatterySettings(this)
                    },
                    onOpenNotificationListenerSettings = {
                        SystemStatusHelper.openNotificationListenerSettings(this)
                    },
                    onToggleKeepAlive = viewModel::toggleKeepAlive,
                    onToggleSensitive = viewModel::toggleSensitiveClipboard,
                    onToggleShortCodes = viewModel::toggleIgnoreShortCodes,
                    onToggleHeadsUp = viewModel::toggleHeadsUp,
                    onSelectTimeout = viewModel::setHeadsUpTimeout,
                    onSandboxTextChanged = viewModel::onSandboxTextChanged,
                    onSandboxShortCodeChanged = viewModel::onSandboxShortCodeChanged,
                    onApplySample = viewModel::applySample,
                    onPasteAndExtract = viewModel::extractFromClipboard,
                    onCopyAndNotify = viewModel::extractAndCopySandbox,
                    onCopyHistoryEntry = { entry ->
                        viewModel.copyCodeAgain(
                            code = entry.code,
                            ruleLabel = entry.rule?.shortLabel ?: "History",
                        )
                    },
                    onCopyPillCode = { code ->
                        viewModel.copyCodeAgain(code = code, ruleLabel = "Banner")
                    },
                    onDismissBanner = viewModel::dismissBanner,
                    onClearHistory = viewModel::clearHistory,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        val incomingText = when (intent.action) {
            Intent.ACTION_SEND -> {
                if (intent.type == "text/plain") {
                    intent.getStringExtra(Intent.EXTRA_TEXT)
                } else {
                    null
                }
            }

            Intent.ACTION_PROCESS_TEXT -> {
                intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()
            }

            else -> null
        }

        if (!incomingText.isNullOrBlank()) {
            viewModel.processIncomingText(text = incomingText)
        }
    }
}
