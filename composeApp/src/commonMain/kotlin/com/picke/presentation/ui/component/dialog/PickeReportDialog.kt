package com.picke.presentation.ui.component.dialog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.comment_report_confirm
import com.picke.resources.comment_report_reason_abuse
import com.picke.resources.comment_report_reason_etc
import com.picke.resources.comment_report_reason_obscene
import com.picke.resources.comment_report_reason_promotion
import com.picke.resources.comment_report_reason_spam
import com.picke.resources.comment_report_title
import com.picke.resources.dialog_dismiss
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private const val REASON_COLUMNS = 2

private object PickeReportDialogDimens {
    val cornerRadius = 6.dp
    val radioSize = 20.dp
    val radioDotSize = 10.dp
}

enum class ReportReason(val label: StringResource) {
    PROMOTION(Res.string.comment_report_reason_promotion),
    SPAM(Res.string.comment_report_reason_spam),
    OBSCENE(Res.string.comment_report_reason_obscene),
    ABUSE(Res.string.comment_report_reason_abuse),
    ETC(Res.string.comment_report_reason_etc)
}

@Composable
fun PickeReportDialog(
    onConfirm: (ReportReason) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedReason by rememberSaveable { mutableStateOf<ReportReason?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(PickeReportDialogDimens.cornerRadius),
            color = PickeTheme.colors.beige500,
            border = BorderStroke(
                ComponentNumberTokens.borderWidthMedium,
                PickeTheme.colors.primary500
            )
        ) {
            Column(
                modifier = Modifier.padding(top = SpacingTokens.s20),
                verticalArrangement = Arrangement.spacedBy(SpacingTokens.s16)
            ) {
                Text(
                    text = stringResource(Res.string.comment_report_title),
                    modifier = Modifier.padding(horizontal = SpacingTokens.s20),
                    color = PickeTheme.colors.primary800,
                    style = PickeTheme.typography.headingSm
                )

                Column(
                    modifier = Modifier.padding(
                        horizontal = SpacingTokens.s20,
                        vertical = SpacingTokens.s12
                    ),
                    verticalArrangement = Arrangement.spacedBy(SpacingTokens.s16)
                ) {
                    ReportReason.entries.chunked(REASON_COLUMNS).forEach { rowReasons ->
                        Row(horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s16)) {
                            rowReasons.forEach { reason ->
                                ReportReasonRadio(
                                    reason = reason,
                                    isSelected = reason == selectedReason,
                                    onClick = { selectedReason = reason },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(REASON_COLUMNS - rowReasons.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth()) {
                    ReportDialogButton(
                        text = stringResource(Res.string.comment_report_confirm),
                        backgroundColor = PickeTheme.colors.secondary50,
                        textColor = if (selectedReason != null) PickeTheme.colors.primary800 else PickeTheme.colors.textMuted,
                        enabled = selectedReason != null,
                        onClick = { selectedReason?.let(onConfirm) },
                        modifier = Modifier.weight(1f)
                    )
                    ReportDialogButton(
                        text = stringResource(Res.string.dialog_dismiss),
                        backgroundColor = PickeTheme.colors.primary500,
                        textColor = PickeTheme.colors.secondary50,
                        enabled = true,
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportReasonRadio(
    reason: ReportReason,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val radioColor = if (isSelected) PickeTheme.colors.primary500 else PickeTheme.colors.textMuted

    Row(
        modifier = modifier.clickable(
            interactionSource = null,
            indication = null,
            onClick = onClick
        ),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s6),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(PickeReportDialogDimens.radioSize)
                .border(
                    width = ComponentNumberTokens.borderWidthMedium,
                    color = radioColor,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(PickeReportDialogDimens.radioDotSize)
                        .background(color = radioColor, shape = CircleShape)
                )
            }
        }

        Text(
            text = stringResource(reason.label),
            color = PickeTheme.colors.textDefault,
            style = PickeTheme.typography.bodySmMedium
        )
    }
}

@Composable
private fun ReportDialogButton(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(backgroundColor)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(SpacingTokens.s12),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            style = PickeTheme.typography.bodySmMedium
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PickeReportDialogPreview() {
    PickeTheme {
        PickeReportDialog(
            onConfirm = {},
            onDismiss = {}
        )
    }
}