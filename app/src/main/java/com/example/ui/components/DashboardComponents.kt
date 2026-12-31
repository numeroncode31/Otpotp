package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FeedbackBanner
import com.example.data.OtpSettings
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintOnPrimary
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun AmoledCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, SurfaceBorder),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MintPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                }
                trailing?.invoke()
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
fun DashboardHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MintContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = stringResource(R.string.app_name),
                    tint = MintPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                )
                Text(
                    text = stringResource(R.string.app_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = MintContainer,
            border = BorderStroke(1.dp, MintBorder),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(MintPrimary),
                )
                Text(
                    text = "LOCAL",
                    style = MaterialTheme.typography.labelSmall,
                    color = MintPrimary,
                )
            }
        }
    }
}

@Composable
fun ReadinessCard(
    notificationsGranted: Boolean,
    batteryUnrestricted: Boolean,
    notificationListenerEnabled: Boolean,
    keepAliveEnabled: Boolean,
    keepAliveRunning: Boolean,
    onRequestNotifications: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenNotificationListenerSettings: () -> Unit,
    onToggleKeepAlive: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    AmoledCard(
        title = stringResource(R.string.section_readiness),
        icon = Icons.Outlined.Lock,
        modifier = modifier,
    ) {
        StatusCheckRow(
            icon = if (notificationsGranted) {
                Icons.Outlined.Notifications
            } else {
                Icons.Outlined.Warning
            },
            title = stringResource(R.string.status_notifications_title),
            subtitle = if (notificationsGranted) {
                stringResource(R.string.status_notifications_granted)
            } else {
                stringResource(R.string.status_notifications_denied)
            },
            accent = if (notificationsGranted) MintPrimary else AmberWarning,
            container = if (notificationsGranted) MintContainer else AmberContainer,
            actionLabel = if (notificationsGranted) null else stringResource(R.string.action_allow),
            actionTag = "request_notifications_button",
            onAction = onRequestNotifications,
        )

        CardDivider()

        StatusCheckRow(
            icon = if (batteryUnrestricted) {
                Icons.Outlined.CheckCircle
            } else {
                Icons.Outlined.Warning
            },
            title = stringResource(R.string.status_battery_title),
            subtitle = if (batteryUnrestricted) {
                stringResource(R.string.status_battery_unrestricted)
            } else {
                stringResource(R.string.status_battery_optimized)
            },
            accent = if (batteryUnrestricted) MintPrimary else AmberWarning,
            container = if (batteryUnrestricted) MintContainer else AmberContainer,
            actionLabel = stringResource(R.string.action_settings),
            actionTag = "battery_settings_button",
            onAction = onOpenBatterySettings,
        )

        CardDivider()

        StatusCheckRow(
            icon = Icons.Outlined.Share,
            title = stringResource(R.string.status_share_title),
            subtitle = stringResource(R.string.status_share_ready),
            accent = MintPrimary,
            container = MintContainer,
            actionLabel = null,
            actionTag = null,
            onAction = null,
        )

        CardDivider()

        StatusCheckRow(
            icon = if (notificationListenerEnabled) {
                Icons.Outlined.CheckCircle
            } else {
                Icons.Outlined.Warning
            },
            title = stringResource(R.string.status_sms_mode_title),
            subtitle = if (notificationListenerEnabled) {
                stringResource(R.string.status_listener_enabled)
            } else {
                stringResource(R.string.status_listener_disabled)
            },
            accent = if (notificationListenerEnabled) MintPrimary else AmberWarning,
            container = if (notificationListenerEnabled) MintContainer else AmberContainer,
            actionLabel = stringResource(R.string.action_settings),
            actionTag = "notification_listener_settings_button",
            onAction = onOpenNotificationListenerSettings,
        )

        CardDivider()

        val keepAliveAccent = when {
            keepAliveRunning -> MintPrimary
            keepAliveEnabled -> AmberWarning
            else -> TextSecondary
        }
        val keepAliveContainer = when {
            keepAliveRunning -> MintContainer
            keepAliveEnabled -> AmberContainer
            else -> SurfaceElevated
        }
        val keepAliveSubtitle = when {
            keepAliveRunning -> stringResource(R.string.status_keepalive_active)
            keepAliveEnabled -> stringResource(R.string.status_keepalive_waiting)
            else -> stringResource(R.string.status_keepalive_paused)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleKeepAlive(!keepAliveEnabled) }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(keepAliveContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (keepAliveRunning) {
                        Icons.Outlined.CheckCircle
                    } else {
                        Icons.Outlined.Notifications
                    },
                    contentDescription = stringResource(R.string.cd_status_icon),
                    tint = keepAliveAccent,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.status_keepalive_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                )
                Text(
                    text = keepAliveSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
            Switch(
                checked = keepAliveEnabled,
                onCheckedChange = onToggleKeepAlive,
                modifier = Modifier.testTag("toggle_keep_alive_service"),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MintOnPrimary,
                    checkedTrackColor = MintPrimary,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = SurfaceElevated,
                    uncheckedBorderColor = SurfaceBorder,
                ),
            )
        }
    }
}

@Composable
private fun StatusCheckRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    container: Color,
    actionLabel: String?,
    actionTag: String?,
    onAction: (() -> Unit)?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(container),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = stringResource(R.string.cd_status_icon),
                tint = accent,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
        if (actionLabel != null && onAction != null) {
            OutlinedButton(
                onClick = onAction,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = accent),
                modifier = Modifier
                    .then(if (actionTag != null) Modifier.testTag(actionTag) else Modifier),
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun ControlsCard(
    settings: OtpSettings,
    onToggleSensitive: (Boolean) -> Unit,
    onToggleShortCodes: (Boolean) -> Unit,
    onToggleHeadsUp: (Boolean) -> Unit,
    onSelectTimeout: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    AmoledCard(
        title = stringResource(R.string.section_controls),
        icon = Icons.Outlined.Settings,
        modifier = modifier,
    ) {
        SettingToggleRow(
            title = stringResource(R.string.toggle_sensitive_title),
            description = stringResource(R.string.toggle_sensitive_desc),
            checked = settings.markClipboardSensitive,
            testTag = "toggle_sensitive_clipboard",
            onCheckedChange = onToggleSensitive,
        )

        CardDivider()

        SettingToggleRow(
            title = stringResource(R.string.toggle_shortcode_title),
            description = stringResource(R.string.toggle_shortcode_desc),
            checked = settings.ignoreShortCodesInBody,
            testTag = "toggle_ignore_short_codes",
            onCheckedChange = onToggleShortCodes,
        )

        CardDivider()

        SettingToggleRow(
            title = stringResource(R.string.toggle_headsup_title),
            description = stringResource(R.string.toggle_headsup_desc),
            checked = settings.headsUpEnabled,
            testTag = "toggle_heads_up_banner",
            onCheckedChange = onToggleHeadsUp,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.timeout_label),
                style = MaterialTheme.typography.titleSmall,
                color = if (settings.headsUpEnabled) TextSecondary else TextTertiary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(10, 20, 30).forEach { seconds ->
                    val selected = settings.headsUpTimeoutSeconds == seconds
                    Surface(
                        modifier = Modifier
                            .testTag("timeout_${seconds}s_button")
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = settings.headsUpEnabled) {
                                onSelectTimeout(seconds)
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            selected && settings.headsUpEnabled -> MintContainer
                            else -> SurfaceElevated
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                selected && settings.headsUpEnabled -> MintPrimary
                                else -> SurfaceBorder
                            },
                        ),
                    ) {
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${seconds}s",
                                style = MaterialTheme.typography.labelMedium,
                                color = when {
                                    selected && settings.headsUpEnabled -> MintPrimary
                                    settings.headsUpEnabled -> TextSecondary
                                    else -> TextTertiary
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = MintOnPrimary,
                checkedTrackColor = MintPrimary,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = SurfaceElevated,
                uncheckedBorderColor = SurfaceBorder,
            ),
        )
    }
}

@Composable
fun FloatingOtpPill(
    banner: FeedbackBanner?,
    onCopyAgain: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = banner != null,
        enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
        modifier = modifier,
    ) {
        val item = banner ?: return@AnimatedVisibility
        val accent = if (item.isError) CoralError else MintPrimary
        val bg = if (item.isError) CoralContainer else Color(0xFF071D15)
        val border = if (item.isError) CoralError.copy(alpha = 0.55f) else MintPrimary.copy(alpha = 0.65f)

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("floating_otp_pill"),
            shape = RoundedCornerShape(18.dp),
            color = bg,
            border = BorderStroke(1.dp, border),
            tonalElevation = 0.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = if (item.isError) {
                        Icons.Rounded.Warning
                    } else {
                        Icons.Rounded.CheckCircle
                    },
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    if (item.code.isNotEmpty()) {
                        Text(
                            text = item.code,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            letterSpacing = 2.sp,
                            color = TextPrimary,
                        )
                    }
                    Text(
                        text = item.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (!item.isError && item.code.isNotEmpty()) {
                    Surface(
                        modifier = Modifier
                            .testTag("pill_copy_again_button")
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onCopyAgain(item.code) },
                        shape = RoundedCornerShape(12.dp),
                        color = MintPrimary,
                    ) {
                        Row(
                            modifier = Modifier
                                .height(48.dp)
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Done,
                                contentDescription = stringResource(R.string.cd_copy_otp),
                                tint = MintOnPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Copy",
                                style = MaterialTheme.typography.labelLarge,
                                color = MintOnPrimary,
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("dismiss_banner_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_dismiss_banner),
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun CardDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 10.dp),
        thickness = 1.dp,
        color = SurfaceBorder,
    )
}
