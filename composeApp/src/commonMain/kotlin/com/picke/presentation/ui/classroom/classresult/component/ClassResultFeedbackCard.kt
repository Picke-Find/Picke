package com.picke.presentation.ui.classroom.classresult.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.classroom.classresult.model.ClassFeedbackCoverage
import com.picke.presentation.ui.classroom.classresult.model.ClassReportState
import com.picke.presentation.ui.classroom.classresult.model.ClassResultLimitedUiModel
import com.picke.presentation.ui.classroom.classresult.model.ClassResultReportUiModel
import com.picke.presentation.ui.classroom.component.ClassRetryChip
import com.picke.presentation.ui.classroom.component.rememberClassDeadlineText
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.class_debate_generating
import com.picke.resources.class_result_ai_before_close
import com.picke.resources.class_result_judgment_basis
import com.picke.resources.class_result_my_opinion_link
import com.picke.resources.class_result_report_failed_message
import com.picke.resources.class_result_report_failed_title
import com.picke.resources.class_result_report_limited
import com.picke.resources.class_result_report_not_eligible
import com.picke.resources.class_result_report_partial
import com.picke.resources.ic_arrow_right_a
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ClassResultFeedbackCard(
    report: ClassResultReportUiModel,
    deadline: LocalDateTime?,
    isRetryVisible: Boolean,
    onRetryClick: () -> Unit,
    onMyOpinionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val deadlineText = rememberClassDeadlineText(deadline)

    val notice = report.feedbackNotice(deadlineText)
    val judgmentBasis = report.judgmentBasis
    val limited = report.limited
    val shape = RoundedCornerShape(RadiusTokens.default)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PickeTheme.colors.cardBaseBackgroundDefault)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.cardBaseBorderDefault,
                shape = shape
            )
    ) {
        if (limited == null && !judgmentBasis.isNullOrBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PickeTheme.colors.colorSurfacePrimaryLight)
                    .padding(SpacingTokens.s16),
                verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6)
            ) {
                ClassResultAiLabel(text = stringResource(Res.string.class_result_judgment_basis))

                Text(
                    text = judgmentBasis,
                    color = PickeTheme.colors.textPrimary,
                    style = PickeTheme.typography.bodyXxsRegular
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SpacingTokens.s16),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s16)
        ) {
            when {
                limited != null -> {
                    ClassResultLimitedNotice(limited = limited)

                    HorizontalDivider(
                        thickness = ComponentNumberTokens.borderWidthRegular,
                        color = PickeTheme.colors.cardBaseBorderDefault
                    )
                }

                report.state == ClassReportState.FAILED -> {
                    ClassResultFailedNotice(
                        isRetryVisible = isRetryVisible,
                        onRetryClick = onRetryClick
                    )

                    HorizontalDivider(
                        thickness = ComponentNumberTokens.borderWidthRegular,
                        color = PickeTheme.colors.cardBaseBorderDefault
                    )
                }

                notice != null -> {
                    Text(
                        text = notice,
                        color = PickeTheme.colors.textMuted,
                        style = PickeTheme.typography.bodyXsRegular
                    )
                    HorizontalDivider(
                        thickness = ComponentNumberTokens.borderWidthRegular,
                        color = PickeTheme.colors.cardBaseBorderDefault
                    )
                }
            }

            report.feedbackItems.forEach { item ->
                ClassResultFeedbackItem(
                    title = stringResource(item.titleRes),
                    content = item.content
                )

                HorizontalDivider(
                    thickness = ComponentNumberTokens.borderWidthRegular,
                    color = PickeTheme.colors.cardBaseBorderDefault
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = null,
                        indication = null,
                        onClick = onMyOpinionClick
                    )
                    .padding(vertical = SpacingTokens.s6),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        Res.string.class_result_my_opinion_link,
                        report.myOpinionCount
                    ),
                    color = PickeTheme.colors.textPrimary,
                    style = PickeTheme.typography.captionLgBold
                )
                Icon(
                    painter = painterResource(Res.drawable.ic_arrow_right_a),
                    contentDescription = null,
                    modifier = Modifier.size(ComponentNumberTokens.iconXs),
                    tint = PickeTheme.colors.textPrimary
                )
            }
        }
    }
}

@Composable
private fun ClassResultLimitedNotice(
    limited: ClassResultLimitedUiModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6)
    ) {
        Text(
            text = limited.headline,
            color = PickeTheme.colors.textDefault,
            style = PickeTheme.typography.bodySmSemiBold
        )
        Text(
            text = limited.message,
            color = PickeTheme.colors.textSubtle,
            style = PickeTheme.typography.bodyXsRegular
        )
        Text(
            text = limited.notice,
            color = PickeTheme.colors.textMuted,
            style = PickeTheme.typography.bodyXxsRegular
        )
    }
}

@Composable
private fun ClassResultFailedNotice(
    isRetryVisible: Boolean,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6)
    ) {
        Text(
            text = stringResource(Res.string.class_result_report_failed_title),
            color = PickeTheme.colors.textDefault,
            style = PickeTheme.typography.bodySmSemiBold
        )
        Text(
            text = stringResource(Res.string.class_result_report_failed_message),
            color = PickeTheme.colors.textSubtle,
            style = PickeTheme.typography.bodyXsRegular
        )

        if (isRetryVisible) {
            ClassRetryChip(onClick = onRetryClick)
        }
    }
}

@Composable
private fun ClassResultFeedbackItem(
    title: String,
    content: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4)
    ) {
        Text(
            text = title,
            color = PickeTheme.colors.textPrimary,
            style = PickeTheme.typography.captionLgSemiBold
        )
        Text(
            text = content,
            color = PickeTheme.colors.textSubtler,
            style = PickeTheme.typography.bodyXsRegular
        )
    }
}

@Composable
private fun ClassResultReportUiModel.feedbackNotice(deadlineText: String): String? = when (state) {
    ClassReportState.BEFORE_CLOSE -> stringResource(Res.string.class_result_ai_before_close, deadlineText)

    ClassReportState.NOT_ELIGIBLE -> stringResource(Res.string.class_result_report_not_eligible)

    ClassReportState.PENDING,
    ClassReportState.GENERATING -> stringResource(Res.string.class_debate_generating)

    ClassReportState.SUCCEEDED -> {
        if (coverage == ClassFeedbackCoverage.PARTIAL) {
            stringResource(Res.string.class_result_report_partial)
        } else {
            null
        }
    }

    ClassReportState.LIMITED -> stringResource(Res.string.class_result_report_limited)

    ClassReportState.FAILED -> null
}

@Preview(name = "생성 완료", showBackground = true)
@Composable
private fun ClassResultFeedbackCardPreview() {
    ClassResultFeedbackCardStatePreview(report = DummyData.dummyClassResultReport)
}

@Preview(name = "일부 발언만 분석", showBackground = true)
@Composable
private fun ClassResultFeedbackCardPartialPreview() {
    ClassResultFeedbackCardStatePreview(
        report = DummyData.dummyClassResultReport.copy(coverage = ClassFeedbackCoverage.PARTIAL)
    )
}

@Preview(name = "분석 불가", showBackground = true)
@Composable
private fun ClassResultFeedbackCardLimitedPreview() {
    ClassResultFeedbackCardStatePreview(
        report = DummyData.dummyClassResultReport.copy(
            state = ClassReportState.LIMITED,
            limited = DummyData.dummyClassResultLimited
        )
    )
}

@Preview(name = "생성 실패", showBackground = true)
@Composable
private fun ClassResultFeedbackCardFailedPreview() {
    ClassResultFeedbackCardStatePreview(
        report = DummyData.dummyClassResultReport.copy(
            state = ClassReportState.FAILED,
            isRetryable = true,
            judgmentBasis = null,
            feedbackItems = emptyList()
        )
    )
}

@Preview(name = "마감 전", showBackground = true)
@Composable
private fun ClassResultFeedbackCardBeforeClosePreview() {
    ClassResultFeedbackCardStatePreview(
        report = DummyData.dummyClassResultReport.copy(
            state = ClassReportState.BEFORE_CLOSE,
            judgmentBasis = null,
            feedbackItems = emptyList()
        )
    )
}

@Composable
private fun ClassResultFeedbackCardStatePreview(report: ClassResultReportUiModel) {
    PickeTheme {
        ClassResultFeedbackCard(
            report = report,
            deadline = DummyData.dummyClassDeadline,
            isRetryVisible = report.isRetryVisible,
            onRetryClick = {},
            onMyOpinionClick = {}
        )
    }
}