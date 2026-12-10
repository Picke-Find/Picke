package com.picke.presentation.ui.classroom.classresult

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.ui.classroom.classresult.component.ClassResultAiInsightCard
import com.picke.presentation.ui.classroom.classresult.component.ClassResultOpinionCard
import com.picke.presentation.ui.classroom.classresult.component.ClassResultParticipationCard
import com.picke.presentation.ui.classroom.classresult.component.ClassResultSkeleton
import com.picke.presentation.ui.classroom.classresult.component.ClassResultStanceCard
import com.picke.presentation.ui.classroom.classresult.model.ClassResultInsightUiModel
import com.picke.presentation.ui.classroom.classresult.model.ClassResultSummaryUiModel
import com.picke.presentation.ui.classroom.classresult.model.ClassResultUiAction
import com.picke.presentation.ui.classroom.classresult.model.ClassResultUiEvent
import com.picke.presentation.ui.classroom.classresult.model.ClassResultUiState
import com.picke.presentation.ui.classroom.component.ClassTitledBlock
import com.picke.presentation.ui.classroom.component.rememberClassDeadlineText
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeBadge
import com.picke.presentation.ui.component.PickeBadgeColor
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.class_deadline_until
import com.picke.resources.class_result_expired_toast
import com.picke.resources.class_result_opinions
import com.picke.resources.class_result_participation
import com.picke.resources.class_result_stance
import com.picke.resources.my_class_status_ended
import com.picke.resources.my_class_status_in_progress
import com.picke.resources.toast_action_failed
import com.picke.resources.toast_load_failed
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ClassResultScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ClassResultViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                ClassResultUiEvent.NavigateBack -> onNavigateBack()

                ClassResultUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))

                ClassResultUiEvent.ShowResultExpiredToast -> toastState.show(getString(Res.string.class_result_expired_toast))

                ClassResultUiEvent.ShowActionFailedToast -> toastState.show(getString(Res.string.toast_action_failed))
            }
        }
    }

    ClassResultContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun ClassResultContent(
    uiState: ClassResultUiState,
    onAction: (ClassResultUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    val summary = uiState.summary

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        PickeTopAppBar(
            backgroundColor = backgroundColor,
            title = PickeTopAppBarTitle.Center(uiState.className),
            onBackClick = { onAction(ClassResultUiAction.BackClick) },
            titleColor = PickeTheme.colors.textSubtler
        )

        when {
            uiState.isLoading -> ClassResultSkeleton(modifier = Modifier.weight(1f))

            summary != null -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    item {
                        ClassResultHeaderSection(
                            isInProgress = uiState.isInProgress,
                            tag = uiState.tag,
                            battleTitle = uiState.battleTitle,
                            deadline = uiState.deadline
                        )
                    }

                    if (uiState.hasSummaryTab) {
                        item {
                            ClassResultSummarySection(
                                summary = summary,
                                insight = uiState.insight,
                                deadline = uiState.deadline,
                                isInsightRetryVisible = uiState.isInsightRetryEnabled,
                                onInsightRetryClick = { onAction(ClassResultUiAction.InsightRetryClick) }
                            )
                        }
                    }
                }
            }

            else -> {
                PickeLoadFailedSection(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(SpacingTokens.s16)
                )
            }
        }
    }
}

@Composable
private fun ClassResultHeaderSection(
    isInProgress: Boolean,
    tag: String?,
    battleTitle: String,
    deadline: LocalDateTime?,
    modifier: Modifier = Modifier
) {
    val deadlineText = rememberClassDeadlineText(deadline)

    val statusTextRes =
        if (isInProgress) Res.string.my_class_status_in_progress else Res.string.my_class_status_ended
    val statusColor = if (isInProgress) PickeBadgeColor.SECONDARY else PickeBadgeColor.TERTIARY

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingTokens.s16, vertical = SpacingTokens.s12),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s6)) {
            PickeBadge(
                text = stringResource(statusTextRes),
                color = statusColor,
                horizontalPadding = SpacingTokens.s4
            )

            tag?.let { tagText ->
                PickeBadge(text = tagText, horizontalPadding = SpacingTokens.s4)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)) {
            Text(
                text = battleTitle,
                color = PickeTheme.colors.textDefault,
                style = PickeTheme.typography.headingXl
            )
            if (deadlineText.isNotEmpty()) {
                Text(
                    text = stringResource(Res.string.class_deadline_until, deadlineText),
                    color = PickeTheme.colors.textMuted,
                    style = PickeTheme.typography.bodyXsRegular
                )
            }
        }
    }
}

@Composable
private fun ClassResultSummarySection(
    summary: ClassResultSummaryUiModel,
    insight: ClassResultInsightUiModel?,
    deadline: LocalDateTime?,
    isInsightRetryVisible: Boolean,
    onInsightRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val titleStyle = PickeTheme.typography.bodySmSemiBold

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = SpacingTokens.s16,
                top = SpacingTokens.s16,
                end = SpacingTokens.s16,
                bottom = SpacingTokens.s24
            ),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s24)
    ) {
        insight?.let {
            ClassResultAiInsightCard(
                insight = it,
                deadline = deadline,
                isRetryVisible = isInsightRetryVisible,
                onRetryClick = onInsightRetryClick
            )
        }

        ClassTitledBlock(
            title = stringResource(Res.string.class_result_participation),
            titleStyle = titleStyle
        ) {
            ClassResultParticipationCard(
                memberCount = summary.memberCount,
                participatedCount = summary.participatedCount,
                commentedCount = summary.commentedCount
            )
        }

        ClassTitledBlock(
            title = stringResource(Res.string.class_result_stance),
            titleStyle = titleStyle
        ) {
            ClassResultStanceCard(stances = summary.stances)
        }

        insight?.bestComment?.let { bestComment ->
            ClassTitledBlock(
                title = stringResource(Res.string.class_result_opinions),
                titleStyle = titleStyle
            ) {
                ClassResultOpinionCard(
                    bestComment = bestComment,
                    mostDebatedComment = insight.mostDebatedComment
                )
            }
        }
    }
}

@Preview(name = "운영자 - 클래스 요약", showBackground = true)
@Composable
private fun ClassResultContentPreview() {
    val classItem = DummyData.dummyMyClasses.first()
    val battle = DummyData.dummyClassBattles.first()

    PickeTheme {
        ClassResultContent(
            uiState = ClassResultUiState(
                isLoading = false,
                className = classItem.title,
                isInProgress = classItem.isInProgress,
                tag = battle.tag,
                battleTitle = battle.title,
                deadline = classItem.deadline,
                hasSummaryTab = true,
                summary = DummyData.dummyClassResultSummary,
                insight = DummyData.dummyClassResultInsight
            ),
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중", showBackground = true)
@Composable
private fun ClassResultContentLoadingPreview() {
    PickeTheme {
        ClassResultContent(
            uiState = ClassResultUiState(),
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패", showBackground = true)
@Composable
private fun ClassResultContentLoadFailedPreview() {
    PickeTheme {
        ClassResultContent(
            uiState = ClassResultUiState(isLoading = false),
            onAction = {}
        )
    }
}