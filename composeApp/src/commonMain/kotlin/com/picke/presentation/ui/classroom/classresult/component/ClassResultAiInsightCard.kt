package com.picke.presentation.ui.classroom.classresult.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.classroom.classresult.model.ClassReportState
import com.picke.presentation.ui.classroom.classresult.model.ClassResultInsightUiModel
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
import com.picke.resources.class_result_ai_insight
import com.picke.resources.class_result_insight_failed
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.stringResource

@Composable
fun ClassResultAiInsightCard(
    insight: ClassResultInsightUiModel,
    deadline: LocalDateTime?,
    isRetryVisible: Boolean,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val deadlineText = rememberClassDeadlineText(deadline)

    val shape = RoundedCornerShape(RadiusTokens.default)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(color = PickeTheme.colors.colorSurfacePrimaryLight, shape = shape)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.colorBorderPrimaryLight,
                shape = shape
            )
            .padding(SpacingTokens.s12),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6)
    ) {
        ClassResultAiLabel(
            text = stringResource(Res.string.class_result_ai_insight),
            style = PickeTheme.typography.captionMdBold
        )

        Text(
            text = insight.insightText(deadlineText),
            color = PickeTheme.colors.textPrimary,
            style = PickeTheme.typography.captionLgRegular
        )

        if (isRetryVisible) {
            ClassRetryChip(onClick = onRetryClick)
        }
    }
}

@Composable
private fun ClassResultInsightUiModel.insightText(deadlineText: String): String = when (state) {
    ClassReportState.BEFORE_CLOSE -> stringResource(Res.string.class_result_ai_before_close, deadlineText)

    ClassReportState.PENDING,
    ClassReportState.GENERATING -> stringResource(Res.string.class_debate_generating)

    ClassReportState.SUCCEEDED,
    ClassReportState.LIMITED -> insightText.orEmpty()

    ClassReportState.NOT_ELIGIBLE,
    ClassReportState.FAILED -> stringResource(Res.string.class_result_insight_failed)
}

@Preview(name = "생성 완료", showBackground = true)
@Composable
private fun ClassResultAiInsightCardPreview() {
    ClassResultAiInsightCardStatePreview(state = ClassReportState.SUCCEEDED)
}

@Preview(name = "마감 전", showBackground = true)
@Composable
private fun ClassResultAiInsightCardBeforeClosePreview() {
    ClassResultAiInsightCardStatePreview(state = ClassReportState.BEFORE_CLOSE)
}

@Preview(name = "생성 중", showBackground = true)
@Composable
private fun ClassResultAiInsightCardGeneratingPreview() {
    ClassResultAiInsightCardStatePreview(state = ClassReportState.GENERATING)
}

@Preview(name = "실패", showBackground = true)
@Composable
private fun ClassResultAiInsightCardFailedPreview() {
    ClassResultAiInsightCardStatePreview(state = ClassReportState.FAILED)
}

@Composable
private fun ClassResultAiInsightCardStatePreview(state: ClassReportState) {
    val insight = DummyData.dummyClassResultInsight.copy(
        state = state,
        isRetryable = state == ClassReportState.FAILED
    )

    PickeTheme {
        ClassResultAiInsightCard(
            insight = insight,
            deadline = DummyData.dummyClassDeadline,
            isRetryVisible = insight.isRetryVisible,
            onRetryClick = {}
        )
    }
}