package com.picke.presentation.ui.classroom.classresult

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.ui.classroom.classresult.component.ClassResultAiInsightCard
import com.picke.presentation.ui.classroom.classresult.component.ClassResultFeedbackCard
import com.picke.presentation.ui.classroom.classresult.component.ClassResultMyVoteCard
import com.picke.presentation.ui.classroom.classresult.component.ClassResultOpinionCard
import com.picke.presentation.ui.classroom.classresult.component.ClassResultParticipationCard
import com.picke.presentation.ui.classroom.classresult.component.ClassResultSkeleton
import com.picke.presentation.ui.classroom.classresult.component.ClassResultStanceCard
import com.picke.presentation.ui.classroom.classresult.model.ClassResultInsightUiModel
import com.picke.presentation.ui.classroom.classresult.model.ClassResultReportUiModel
import com.picke.presentation.ui.classroom.classresult.model.ClassResultSummaryUiModel
import com.picke.presentation.ui.classroom.classresult.model.ClassResultTab
import com.picke.presentation.ui.classroom.classresult.model.ClassResultUiAction
import com.picke.presentation.ui.classroom.classresult.model.ClassResultUiEvent
import com.picke.presentation.ui.classroom.classresult.model.ClassResultUiState
import com.picke.presentation.ui.classroom.component.ClassTitledBlock
import com.picke.presentation.ui.classroom.component.rememberClassDeadlineText
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeBadge
import com.picke.presentation.ui.component.PickeBadgeColor
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickeTabBar
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.class_deadline_until
import com.picke.resources.class_result_ai_feedback
import com.picke.resources.class_result_expired_toast
import com.picke.resources.class_result_my_vote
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

private object ClassResultScreenDimens {
    val tabContentTopPadding = 28.dp
}

private const val TAB_ITEM_INDEX = 1

@Composable
fun ClassResultScreen(
    onNavigateBack: () -> Unit,
    onNavigateToClassMyOpinion: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ClassResultViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                ClassResultUiEvent.NavigateBack -> onNavigateBack()

                is ClassResultUiEvent.NavigateToClassMyOpinion -> onNavigateToClassMyOpinion(event.classId)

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

    val tabLabels = ClassResultTab.entries.map { stringResource(it.labelRes) }

    val listState = rememberLazyListState()

    val summary = uiState.summary
    val report = uiState.report
    val sectionTopPadding =
        if (uiState.isTabVisible) ClassResultScreenDimens.tabContentTopPadding else SpacingTokens.s16

    LaunchedEffect(uiState.visibleTab) {
        if (listState.firstVisibleItemIndex >= TAB_ITEM_INDEX) listState.scrollToItem(TAB_ITEM_INDEX)
    }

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
                        .weight(1f),
                    state = listState
                ) {
                    item {
                        ClassResultHeaderSection(
                            isInProgress = uiState.isInProgress,
                            tag = uiState.tag,
                            battleTitle = uiState.battleTitle,
                            deadline = uiState.deadline
                        )
                    }

                    if (uiState.isTabVisible) {
                        stickyHeader {
                            PickeTabBar(
                                tabs = tabLabels,
                                selectedTabIndex = uiState.visibleTab.ordinal,
                                onTabSelected = { index ->
                                    val tab = ClassResultTab.entries[index]
                                    onAction(ClassResultUiAction.TabSelect(tab))
                                },
                                modifier = Modifier.background(backgroundColor)
                            )
                        }
                    }

                    item {
                        when (uiState.visibleTab) {
                            ClassResultTab.SUMMARY -> {
                                ClassResultSummarySection(
                                    summary = summary,
                                    insight = uiState.insight,
                                    deadline = uiState.deadline,
                                    topPadding = sectionTopPadding,
                                    isInsightRetryVisible = uiState.isInsightRetryEnabled,
                                    onInsightRetryClick = { onAction(ClassResultUiAction.InsightRetryClick) }
                                )
                            }

                            ClassResultTab.REPORT -> {
                                report?.let {
                                    ClassResultReportSection(
                                        report = it,
                                        receivedLikeCount = uiState.receivedLikeCount,
                                        deadline = uiState.deadline,
                                        topPadding = sectionTopPadding,
                                        isReportRetryVisible = uiState.isReportRetryEnabled,
                                        onReportRetryClick = { onAction(ClassResultUiAction.ReportRetryClick) },
                                        onMyOpinionClick = { onAction(ClassResultUiAction.MyOpinionClick) }
                                    )
                                }
                            }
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
    topPadding: Dp,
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
                top = topPadding,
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

@Composable
private fun ClassResultReportSection(
    report: ClassResultReportUiModel,
    receivedLikeCount: Int?,
    deadline: LocalDateTime?,
    topPadding: Dp,
    isReportRetryVisible: Boolean,
    onReportRetryClick: () -> Unit,
    onMyOpinionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val titleStyle = PickeTheme.typography.bodySmSemiBold

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = SpacingTokens.s16,
                top = topPadding,
                end = SpacingTokens.s16,
                bottom = SpacingTokens.s24
            ),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s24)
    ) {
        ClassTitledBlock(
            title = stringResource(Res.string.class_result_my_vote),
            titleStyle = titleStyle
        ) {
            ClassResultMyVoteCard(
                report = report,
                receivedLikeCount = receivedLikeCount
            )
        }

        ClassTitledBlock(
            title = stringResource(Res.string.class_result_ai_feedback),
            titleStyle = titleStyle
        ) {
            ClassResultFeedbackCard(
                report = report,
                deadline = deadline,
                isRetryVisible = isReportRetryVisible,
                onRetryClick = onReportRetryClick,
                onMyOpinionClick = onMyOpinionClick
            )
        }
    }
}

@Preview(name = "운영자 참여 - 클래스 요약", showBackground = true)
@Composable
private fun ClassResultContentPreview() {
    ClassResultContentStatePreview(
        hasSummaryTab = true,
        insight = DummyData.dummyClassResultInsight,
        report = DummyData.dummyClassResultReport
    )
}

@Preview(name = "운영자 참여 - 내 리포트", showBackground = true)
@Composable
private fun ClassResultContentReportPreview() {
    ClassResultContentStatePreview(
        hasSummaryTab = true,
        insight = DummyData.dummyClassResultInsight,
        report = DummyData.dummyClassResultReport,
        selectedTab = ClassResultTab.REPORT
    )
}

@Preview(name = "운영자 미참여", showBackground = true)
@Composable
private fun ClassResultContentOwnerNotParticipatedPreview() {
    ClassResultContentStatePreview(
        hasSummaryTab = true,
        insight = DummyData.dummyClassResultInsight,
        report = null
    )
}

@Preview(name = "멤버", showBackground = true)
@Composable
private fun ClassResultContentMemberPreview() {
    ClassResultContentStatePreview(
        hasSummaryTab = false,
        insight = null,
        report = DummyData.dummyClassResultReport
    )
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

@Composable
private fun ClassResultContentStatePreview(
    hasSummaryTab: Boolean,
    insight: ClassResultInsightUiModel?,
    report: ClassResultReportUiModel?,
    selectedTab: ClassResultTab = ClassResultTab.SUMMARY
) {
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
                hasSummaryTab = hasSummaryTab,
                hasReportTab = report != null,
                summary = DummyData.dummyClassResultSummary,
                insight = insight,
                report = report,
                receivedLikeCount = 12,
                selectedTab = selectedTab
            ),
            onAction = {}
        )
    }
}