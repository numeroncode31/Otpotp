package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.MainViewModel
import com.example.R
import com.example.core.OtpExtractionResult
import com.example.data.OtpHistoryEntry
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
import com.example.ui.theme.SurfaceBorderStrong
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SandboxCard(
    sandboxText: String,
    sandboxShortCode: String,
    result: OtpExtractionResult,
    onTextChanged: (String) -> Unit,
    onShortCodeChanged: (String) -> Unit,
    onApplySample: (String, String) -> Unit,
    onPasteAndExtract: () -> Unit,
    onCopyAndNotify: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AmoledCard(
        title = stringResource(R.string.section_sandbox),
        icon = Icons.Outlined.Edit,
        modifier = modifier,
    ) {
        // Quick rule test chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SampleChip(
                label = stringResource(R.string.sample_ohid),
                testTag = "sample_ohid_chip",
                onClick = { onApplySample(MainViewModel.SAMPLE_OHID, "") },
            )
            SampleChip(
                label = stringResource(R.string.sample_cashapp),
                testTag = "sample_cashapp_chip",
                onClick = { onApplySample(MainViewModel.SAMPLE_CASH_APP, "") },
            )
            SampleChip(
                label = stringResource(R.string.sample_standard),
                testTag = "sample_standard_chip",
                onClick = { onApplySample(MainViewModel.SAMPLE_STANDARD, "89652") },
            )
            SampleChip(
                label = stringResource(R.string.sample_blocked),
                testTag = "sample_blocked_chip",
                onClick = { onApplySample(MainViewModel.SAMPLE_BLOCKED, "") },
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = sandboxText,
            onValueChange = onTextChanged,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sandbox_sms_input"),
            placeholder = {
                Text(
                    text = stringResource(R.string.sandbox_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextTertiary,
                )
            },
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                color = TextPrimary,
            ),
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(14.dp),
            trailingIcon = {
                if (sandboxText.isNotEmpty()) {
                    IconButton(
                        onClick = { onTextChanged("") },
                        modifier = Modifier.testTag("clear_sandbox_input_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = stringResource(R.string.cd_clear_input),
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceElevated,
                unfocusedContainerColor = SurfaceElevated,
                focusedBorderColor = MintPrimary,
                unfocusedBorderColor = SurfaceBorderStrong,
                cursorColor = MintPrimary,
            ),
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = sandboxShortCode,
            onValueChange = onShortCodeChanged,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sandbox_shortcode_input"),
            placeholder = {
                Text(
                    text = stringResource(R.string.sandbox_shortcode_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextTertiary,
                )
            },
            textStyle = MaterialTheme.typography.bodySmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                color = TextPrimary,
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceElevated,
                unfocusedContainerColor = SurfaceElevated,
                focusedBorderColor = CyanSecondary,
                unfocusedBorderColor = SurfaceBorder,
                cursorColor = CyanSecondary,
            ),
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Live extraction inspection panel
        ExtractionPreviewPanel(result = result)

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onPasteAndExtract,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, SurfaceBorderStrong),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("paste_extract_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = stringResource(R.string.action_paste_extract),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Button(
                onClick = onCopyAndNotify,
                enabled = result.isMatch,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MintPrimary,
                    contentColor = MintOnPrimary,
                    disabledContainerColor = SurfaceElevated,
                    disabledContentColor = TextTertiary,
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("copy_and_notify_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Done,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = stringResource(R.string.action_copy_and_notify),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SampleChip(
    label: String,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = SurfaceElevated,
        border = BorderStroke(1.dp, SurfaceBorderStrong),
    ) {
        Box(
            modifier = Modifier
                .height(48.dp)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ExtractionPreviewPanel(result: OtpExtractionResult) {
    val isMatch = result.isMatch
    val accent = if (isMatch) MintPrimary else CoralError
    val bg = if (isMatch) MintContainer else CoralContainer
    val border = if (isMatch) MintBorder else CoralError.copy(alpha = 0.35f)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("extraction_preview_panel"),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = if (isMatch) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                        contentDescription = stringResource(R.string.cd_status_icon),
                        tint = accent,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (isMatch) "EXTRACTED OUTPUT" else "NO MATCH",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                    )
                }

                if (result.matchedRule != null) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = CyanContainer,
                    ) {
                        Text(
                            text = "${result.matchedRule.shortLabel} · ${result.matchedRule.displayLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanSecondary,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (isMatch && result.extractedCode != null) {
                Text(
                    text = result.extractedCode,
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary,
                    modifier = Modifier.testTag("extracted_otp_value"),
                )
            } else {
                Text(
                    text = result.blockedReason ?: "Paste an SMS message above",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MetaTag(
                    label = stringResource(R.string.label_keyword_gate),
                    value = result.matchedKeyword ?: "Blocked",
                    accent = if (result.matchedKeyword != null) MintPrimary else CoralError,
                )
                if (result.discardedPrefix != null) {
                    MetaTag(
                        label = "Discarded",
                        value = result.discardedPrefix,
                        accent = TextSecondary,
                    )
                }
                if (result.strippedSenderDigits) {
                    MetaTag(
                        label = "Sender",
                        value = "Stripped",
                        accent = CyanSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun MetaTag(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
) {
    Column {
        Text(
            text = label.uppercase(Locale.US),
            style = MaterialTheme.typography.labelSmall,
            color = TextTertiary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = accent,
        )
    }
}

@Composable
fun HistoryCard(
    history: List<OtpHistoryEntry>,
    onCopyAgain: (OtpHistoryEntry) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val timeFormat = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }

    AmoledCard(
        title = stringResource(R.string.section_history),
        icon = Icons.Outlined.List,
        modifier = modifier,
        trailing = {
            if (history.isNotEmpty()) {
                TextButton(
                    onClick = onClearHistory,
                    modifier = Modifier.testTag("clear_history_button"),
                    colors = ButtonDefaults.textButtonColors(contentColor = CoralError),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(
                        text = stringResource(R.string.action_clear_history),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        },
    ) {
        Text(
            text = stringResource(R.string.history_limit_caption),
            style = MaterialTheme.typography.bodySmall,
            color = TextTertiary,
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (history.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = SurfaceElevated,
                border = BorderStroke(1.dp, SurfaceBorder),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DateRange,
                        contentDescription = null,
                        tint = TextTertiary,
                        modifier = Modifier.size(28.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.history_empty_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.history_empty_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        } else {
            history.forEachIndexed { index, entry ->
                if (index > 0) CardDivider()
                HistoryRow(
                    entry = entry,
                    formattedTime = timeFormat.format(Date(entry.timestampMillis)),
                    onCopyAgain = { onCopyAgain(entry) },
                )
            }
        }
    }
}

@Composable
private fun HistoryRow(
    entry: OtpHistoryEntry,
    formattedTime: String,
    onCopyAgain: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = entry.code,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    letterSpacing = 1.5.sp,
                    color = MintPrimary,
                )
                entry.rule?.let { rule ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(CyanContainer)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = rule.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanSecondary,
                        )
                    }
                }
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary,
                )
            }
            if (entry.maskedPreview.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = entry.maskedPreview,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        IconButton(
            onClick = onCopyAgain,
            modifier = Modifier.testTag("history_copy_button_${entry.id}"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Done,
                contentDescription = stringResource(R.string.cd_copy_otp),
                tint = TextPrimary,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}
