package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.MainUiState
import com.example.data.OtpHistoryEntry
import com.example.ui.components.ControlsCard
import com.example.ui.components.DashboardHeader
import com.example.ui.components.FloatingOtpPill
import com.example.ui.components.HistoryCard
import com.example.ui.components.ReadinessCard
import com.example.ui.components.SandboxCard
import com.example.ui.theme.AmoledBlack

@Composable
fun OtpLiaisonScreen(
    uiState: MainUiState,
    onRequestNotifications: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenNotificationListenerSettings: () -> Unit,
    onToggleKeepAlive: (Boolean) -> Unit,
    onToggleSensitive: (Boolean) -> Unit,
    onToggleShortCodes: (Boolean) -> Unit,
    onToggleHeadsUp: (Boolean) -> Unit,
    onSelectTimeout: (Int) -> Unit,
    onSandboxTextChanged: (String) -> Unit,
    onSandboxShortCodeChanged: (String) -> Unit,
    onApplySample: (String, String) -> Unit,
    onPasteAndExtract: () -> Unit,
    onCopyAndNotify: () -> Unit,
    onCopyHistoryEntry: (OtpHistoryEntry) -> Unit,
    onCopyPillCode: (String) -> Unit,
    onDismissBanner: () -> Unit,
    onClearHistory: () -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AmoledBlack,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val isExpanded = maxWidth >= 700.dp

            if (isExpanded) {
                // Canonical two-column supporting-pane layout for tablets / unfolded foldables
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item(key = "header") {
                        DashboardHeader()
                    }
                    item(key = "two_pane_body") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            androidx.compose.foundation.layout.Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                ReadinessCard(
                                    notificationsGranted = uiState.notificationsGranted,
                                    batteryUnrestricted = uiState.batteryUnrestricted,
                                    notificationListenerEnabled = uiState.notificationListenerEnabled,
                                    keepAliveEnabled = uiState.settings.keepAliveEnabled,
                                    keepAliveRunning = uiState.keepAliveRunning,
                                    onRequestNotifications = onRequestNotifications,
                                    onOpenBatterySettings = onOpenBatterySettings,
                                    onOpenNotificationListenerSettings = onOpenNotificationListenerSettings,
                                    onToggleKeepAlive = onToggleKeepAlive,
                                )
                                ControlsCard(
                                    settings = uiState.settings,
                                    onToggleSensitive = onToggleSensitive,
                                    onToggleShortCodes = onToggleShortCodes,
                                    onToggleHeadsUp = onToggleHeadsUp,
                                    onSelectTimeout = onSelectTimeout,
                                )
                            }
                            androidx.compose.foundation.layout.Column(
                                modifier = Modifier.weight(1.1f),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                SandboxCard(
                                    sandboxText = uiState.sandboxText,
                                    sandboxShortCode = uiState.sandboxShortCode,
                                    result = uiState.sandboxResult,
                                    onTextChanged = onSandboxTextChanged,
                                    onShortCodeChanged = onSandboxShortCodeChanged,
                                    onApplySample = onApplySample,
                                    onPasteAndExtract = onPasteAndExtract,
                                    onCopyAndNotify = onCopyAndNotify,
                                )
                                HistoryCard(
                                    history = uiState.history,
                                    onCopyAgain = onCopyHistoryEntry,
                                    onClearHistory = onClearHistory,
                                )
                            }
                        }
                    }
                }
            } else {
                // Focused single-column AMOLED dashboard for Galaxy S25 Edge
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .padding(horizontal = 16.dp),
                        contentPadding = PaddingValues(top = 12.dp, bottom = 104.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        item(key = "header") {
                            DashboardHeader()
                        }
                        item(key = "sandbox") {
                            SandboxCard(
                                sandboxText = uiState.sandboxText,
                                sandboxShortCode = uiState.sandboxShortCode,
                                result = uiState.sandboxResult,
                                onTextChanged = onSandboxTextChanged,
                                onShortCodeChanged = onSandboxShortCodeChanged,
                                onApplySample = onApplySample,
                                onPasteAndExtract = onPasteAndExtract,
                                onCopyAndNotify = onCopyAndNotify,
                            )
                        }
                        item(key = "readiness") {
                            ReadinessCard(
                                notificationsGranted = uiState.notificationsGranted,
                                batteryUnrestricted = uiState.batteryUnrestricted,
                                notificationListenerEnabled = uiState.notificationListenerEnabled,
                                keepAliveEnabled = uiState.settings.keepAliveEnabled,
                                keepAliveRunning = uiState.keepAliveRunning,
                                onRequestNotifications = onRequestNotifications,
                                onOpenBatterySettings = onOpenBatterySettings,
                                onOpenNotificationListenerSettings = onOpenNotificationListenerSettings,
                                onToggleKeepAlive = onToggleKeepAlive,
                            )
                        }
                        item(key = "controls") {
                            ControlsCard(
                                settings = uiState.settings,
                                onToggleSensitive = onToggleSensitive,
                                onToggleShortCodes = onToggleShortCodes,
                                onToggleHeadsUp = onToggleHeadsUp,
                                onSelectTimeout = onSelectTimeout,
                            )
                        }
                        item(key = "history") {
                            HistoryCard(
                                history = uiState.history,
                                onCopyAgain = onCopyHistoryEntry,
                                onClearHistory = onClearHistory,
                            )
                        }
                        item(key = "footer_spacer") {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }

            // Dismissible floating pill confirmation overlay for immediate in-app re-copy
            FloatingOtpPill(
                banner = uiState.feedbackBanner,
                onCopyAgain = onCopyPillCode,
                onDismiss = onDismissBanner,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 560.dp)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
    }
}
