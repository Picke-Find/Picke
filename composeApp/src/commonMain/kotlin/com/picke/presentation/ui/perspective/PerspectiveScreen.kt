package com.picke.presentation.ui.perspective

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeCommentInput
import com.picke.presentation.ui.component.PickeEmptyState
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickePullToRefreshBox
import com.picke.presentation.ui.component.PickeSortFilterChip
import com.picke.presentation.ui.component.PickeTabBar
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTextAction
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.component.dialog.PickeConfirmDialog
import com.picke.presentation.ui.component.dialog.PickeConfirmDialogStyle
import com.picke.presentation.ui.component.dialog.PickeReportDialog
import com.picke.presentation.ui.component.dialog.PickeSingleActionDialog
import com.picke.presentation.ui.component.dialog.PickeSingleActionDialogStyle
import com.picke.presentation.ui.component.pagingItems
import com.picke.presentation.ui.perspective.component.PerspectiveItemCard
import com.picke.presentation.ui.perspective.component.PerspectiveListSkeleton
import com.picke.presentation.ui.perspective.component.PerspectiveOpinionBadge
import com.picke.presentation.ui.perspective.component.PerspectiveRatioBar
import com.picke.presentation.ui.perspective.component.PerspectiveSkeleton
import com.picke.presentation.ui.perspective.component.PerspectiveStatsOption
import com.picke.presentation.ui.perspective.model.PerspectiveBattleUiModel
import com.picke.presentation.ui.perspective.model.PerspectiveDialog
import com.picke.presentation.ui.perspective.model.PerspectiveSort
import com.picke.presentation.ui.perspective.model.PerspectiveUiAction
import com.picke.presentation.ui.perspective.model.PerspectiveUiEvent
import com.picke.presentation.ui.perspective.model.PerspectiveUiModel
import com.picke.presentation.ui.perspective.model.PerspectiveUiState
import com.picke.presentation.ui.perspective.model.PerspectiveVoteOptionUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.class_comment_delete_blocked
import com.picke.resources.class_comment_required
import com.picke.resources.comment_class_closed_message
import com.picke.resources.comment_class_submit_failed_message
import com.picke.resources.comment_class_submit_failed_retry
import com.picke.resources.comment_delete_confirm
import com.picke.resources.comment_empty_all
import com.picke.resources.comment_empty_option
import com.picke.resources.comment_input_hint_edit
import com.picke.resources.comment_input_hint_perspective
import com.picke.resources.comment_like_own_perspective
import com.picke.resources.comment_perspective_delete_message
import com.picke.resources.comment_perspective_title
import com.picke.resources.comment_report_duplicate
import com.picke.resources.comment_report_success
import com.picke.resources.comment_sort_latest
import com.picke.resources.comment_sort_popular
import com.picke.resources.comment_tab_all
import com.picke.resources.dialog_ok
import com.picke.resources.ic_report
import com.picke.resources.toast_action_failed
import com.picke.resources.toast_load_failed
import com.picke.resources.top_app_bar_report
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private const val STATS_OPTION_COUNT = 2
private const val MAX_FIXED_TAB_COUNT = 3

private object PerspectiveScreenDimens {
    val statsBadgeTopPadding = 10.dp
}

@Composable
fun PerspectiveScreen(
    onNavigateBack: () -> Unit,
    onNavigateToClassResult: (Long) -> Unit,
    onNavigateToComment: (Long, Long?) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PerspectiveViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val perspectives = viewModel.perspectives.collectAsLazyPagingItems()

    val focusManager = LocalFocusManager.current
    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                PerspectiveUiEvent.NavigateBack -> onNavigateBack()

                is PerspectiveUiEvent.NavigateToClassResult -> onNavigateToClassResult(event.classId)

                is PerspectiveUiEvent.NavigateToComment -> {
                    onNavigateToComment(event.perspectiveId, event.classId)
                }

                PerspectiveUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))

                PerspectiveUiEvent.ShowCommentRequiredToast -> toastState.show(getString(Res.string.class_comment_required))

                PerspectiveUiEvent.ShowActionFailedToast -> toastState.show(getString(Res.string.toast_action_failed))

                PerspectiveUiEvent.ShowOwnPerspectiveLikeToast -> toastState.show(getString(Res.string.comment_like_own_perspective))

                PerspectiveUiEvent.ShowPerspectiveRequiredToast -> toastState.show(getString(Res.string.class_comment_delete_blocked))

                PerspectiveUiEvent.ShowReportedToast -> toastState.show(getString(Res.string.comment_report_success))

                PerspectiveUiEvent.ShowAlreadyReportedToast -> toastState.show(getString(Res.string.comment_report_duplicate))

                PerspectiveUiEvent.HideKeyboard -> focusManager.clearFocus()
            }
        }
    }

    PerspectiveContent(
        uiState = uiState,
        perspectives = perspectives,
        inputFieldState = viewModel.inputFieldState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun PerspectiveContent(
    uiState: PerspectiveUiState,
    perspectives: LazyPagingItems<PerspectiveUiModel>,
    inputFieldState: TextFieldState,
    onAction: (PerspectiveUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    val defaultTitle = stringResource(Res.string.comment_perspective_title)

    val battle = uiState.battle
    val battleTitle = battle?.battleTitle ?: ""
    val title = battleTitle.ifBlank { defaultTitle }
    val selectedOption = battle?.voteOptions?.find { it.optionId == uiState.selectedOptionId }
    val listStates = remember(uiState.sort) { mutableMapOf<Long?, LazyListState>() }
    val listState = listStates.getOrPut(uiState.selectedOptionId) { LazyListState() }
    val emptyMessage = if (selectedOption != null) {
        stringResource(Res.string.comment_empty_option, selectedOption.title)
    } else {
        stringResource(Res.string.comment_empty_all)
    }
    val isClassClosed = uiState.classSetting?.isClosed == true
    val inputHintRes = perspectiveInputHintRes(
        isClassClosed = isClassClosed,
        isEditing = uiState.editingPerspectiveId != null
    )
    val inputHint = stringResource(inputHintRes)

    LaunchedEffect(uiState.myPerspective) {
        listState.scrollToItem(0)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            PickeTopAppBar(
                backgroundColor = backgroundColor,
                modifier = Modifier.statusBarsPadding(),
                title = PickeTopAppBarTitle.Center(title),
                onBackClick = { onAction(PerspectiveUiAction.BackClick) },
                actions = {
                    if (uiState.isClassBattle) {
                        PickeTopAppBarTextAction(
                            icon = Res.drawable.ic_report,
                            text = stringResource(Res.string.top_app_bar_report),
                            onClick = { onAction(PerspectiveUiAction.ClassReportClick) }
                        )
                    }
                }
            )
        },
        bottomBar = {
            PickeCommentInput(
                textFieldState = inputFieldState,
                hintText = inputHint,
                onSubmit = {
                    onAction(PerspectiveUiAction.SubmitClick(inputFieldState.text.toString()))
                },
                editingId = uiState.editingPerspectiveId,
                enabled = !isClassClosed
            )
        },
        containerColor = backgroundColor,
        contentWindowInsets = WindowInsets(0.dp)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading -> PerspectiveSkeleton(modifier = Modifier.weight(1f))

                battle != null -> {
                    PerspectiveStatsSection(
                        battle = battle,
                        isOptionImageVisible = uiState.classSetting?.isAiBattle != true
                    )

                    PerspectiveFilterSection(
                        voteOptions = battle.voteOptions,
                        selectedOption = selectedOption,
                        selectedSort = uiState.sort,
                        onOptionSelect = { optionId ->
                            onAction(PerspectiveUiAction.OptionTabSelect(optionId))
                        },
                        onSortSelect = { sort -> onAction(PerspectiveUiAction.SortSelect(sort)) }
                    )

                    PerspectiveListSection(
                        perspectives = perspectives,
                        myReviewingPerspective = uiState.myReviewingPerspective,
                        emptyMessage = emptyMessage,
                        isRefreshing = uiState.isRefreshing,
                        isClosed = isClassClosed,
                        listState = listState,
                        onRefresh = { onAction(PerspectiveUiAction.Refresh) },
                        onPerspectiveClick = { perspectiveId ->
                            onAction(PerspectiveUiAction.PerspectiveClick(perspectiveId))
                        },
                        onLikeClick = { item ->
                            val action = PerspectiveUiAction.LikeClick(
                                perspectiveId = item.perspectiveId,
                                isLiked = item.isLiked,
                                isMine = item.isMine
                            )
                            onAction(action)
                        },
                        onEditClick = { item ->
                            val action = PerspectiveUiAction.EditClick(
                                perspectiveId = item.perspectiveId,
                                content = item.content
                            )
                            onAction(action)
                        },
                        onDeleteClick = { perspectiveId ->
                            onAction(PerspectiveUiAction.DeleteClick(perspectiveId))
                        },
                        onReportClick = { perspectiveId ->
                            onAction(PerspectiveUiAction.ReportClick(perspectiveId))
                        },
                        modifier = Modifier.weight(1f)
                    )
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

    if (uiState.dialog is PerspectiveDialog.Delete) {
        PickeConfirmDialog(
            message = stringResource(Res.string.comment_perspective_delete_message),
            onConfirm = { onAction(PerspectiveUiAction.DeleteConfirm) },
            onDismiss = { onAction(PerspectiveUiAction.DialogDismiss) },
            confirmText = stringResource(Res.string.comment_delete_confirm),
            style = PickeConfirmDialogStyle.HEADING
        )
    }

    if (uiState.dialog is PerspectiveDialog.Report) {
        PickeReportDialog(
            onConfirm = { onAction(PerspectiveUiAction.ReportConfirm) },
            onDismiss = { onAction(PerspectiveUiAction.DialogDismiss) }
        )
    }

    if (uiState.dialog is PerspectiveDialog.SubmitFailed) {
        PickeConfirmDialog(
            message = stringResource(Res.string.comment_class_submit_failed_message),
            onConfirm = {
                onAction(PerspectiveUiAction.SubmitRetryConfirm(inputFieldState.text.toString()))
            },
            onDismiss = { onAction(PerspectiveUiAction.DialogDismiss) },
            confirmText = stringResource(Res.string.comment_class_submit_failed_retry)
        )
    }

    if (uiState.dialog is PerspectiveDialog.ClassClosed) {
        PickeSingleActionDialog(
            message = stringResource(Res.string.comment_class_closed_message),
            buttonText = stringResource(Res.string.dialog_ok),
            onConfirm = { onAction(PerspectiveUiAction.DialogDismiss) },
            onDismiss = { onAction(PerspectiveUiAction.DialogDismiss) },
            style = PickeSingleActionDialogStyle.BODY
        )
    }
}

@Composable
private fun PerspectiveStatsSection(
    battle: PerspectiveBattleUiModel,
    isOptionImageVisible: Boolean,
    modifier: Modifier = Modifier
) {
    if (battle.voteOptions.size < STATS_OPTION_COUNT) return

    val leftOption = battle.voteOptions.first()
    val rightOption = battle.voteOptions.last()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingTokens.s16, vertical = SpacingTokens.s4),
        verticalAlignment = Alignment.Bottom
    ) {
        PerspectiveStatsOption(option = leftOption, isImageVisible = isOptionImageVisible)

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = PerspectiveScreenDimens.statsBadgeTopPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PerspectiveOpinionBadge(opinionChanged = battle.opinionChanged)
            PerspectiveRatioBar(ratio = leftOption.ratio)
        }

        PerspectiveStatsOption(option = rightOption, isImageVisible = isOptionImageVisible)
    }
}

@Composable
private fun PerspectiveFilterSection(
    voteOptions: List<PerspectiveVoteOptionUiModel>,
    selectedOption: PerspectiveVoteOptionUiModel?,
    selectedSort: PerspectiveSort,
    onOptionSelect: (Long?) -> Unit,
    onSortSelect: (PerspectiveSort) -> Unit,
    modifier: Modifier = Modifier
) {
    val allTabTitle = stringResource(Res.string.comment_tab_all)

    val tabs = listOf(allTabTitle) + voteOptions.map { it.title }
    val tabOptionIds = listOf(null) + voteOptions.map { it.optionId }

    Column(modifier = modifier) {
        PickeTabBar(
            tabs = tabs,
            selectedTabIndex = tabOptionIds.indexOf(selectedOption?.optionId),
            onTabSelected = { index -> onOptionSelect(tabOptionIds[index]) },
            isScrollable = tabs.size > MAX_FIXED_TAB_COUNT
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = SpacingTokens.s16,
                    top = SpacingTokens.s16,
                    end = SpacingTokens.s16,
                    bottom = SpacingTokens.s6
                ),
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
        ) {
            PerspectiveSort.entries.forEach { sort ->
                val labelRes = when (sort) {
                    PerspectiveSort.POPULAR -> Res.string.comment_sort_popular

                    PerspectiveSort.LATEST -> Res.string.comment_sort_latest
                }

                PickeSortFilterChip(
                    text = stringResource(labelRes),
                    isSelected = sort == selectedSort,
                    onClick = { onSortSelect(sort) }
                )
            }
        }
    }
}

@Composable
private fun PerspectiveListSection(
    perspectives: LazyPagingItems<PerspectiveUiModel>,
    myReviewingPerspective: PerspectiveUiModel?,
    emptyMessage: String,
    isRefreshing: Boolean,
    isClosed: Boolean,
    listState: LazyListState,
    onRefresh: () -> Unit,
    onPerspectiveClick: (Long) -> Unit,
    onLikeClick: (PerspectiveUiModel) -> Unit,
    onEditClick: (PerspectiveUiModel) -> Unit,
    onDeleteClick: (Long) -> Unit,
    onReportClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    PickePullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState
        ) {
            if (myReviewingPerspective != null) {
                item {
                    PerspectiveItemCard(
                        item = myReviewingPerspective,
                        isReadOnly = isClosed,
                        onEditClick = { onEditClick(myReviewingPerspective) },
                        onDeleteClick = { onDeleteClick(myReviewingPerspective.perspectiveId) }
                    )
                }
            }

            pagingItems(
                items = perspectives,
                skeleton = { PerspectiveListSkeleton() },
                empty = {
                    if (myReviewingPerspective == null) {
                        PickeEmptyState(
                            message = emptyMessage,
                            modifier = Modifier.fillParentMaxSize()
                        )
                    }
                }
            ) { item ->
                PerspectiveItemCard(
                    item = item,
                    isReadOnly = isClosed,
                    onClick = { onPerspectiveClick(item.perspectiveId) },
                    onLikeClick = { onLikeClick(item) },
                    onEditClick = { onEditClick(item) },
                    onDeleteClick = { onDeleteClick(item.perspectiveId) },
                    onReportClick = { onReportClick(item.perspectiveId) }
                )
            }
        }
    }
}

private fun perspectiveInputHintRes(isClassClosed: Boolean, isEditing: Boolean): StringResource =
    when {
        isClassClosed -> Res.string.comment_class_closed_message
        isEditing -> Res.string.comment_input_hint_edit
        else -> Res.string.comment_input_hint_perspective
    }

@Preview(name = "일반 배틀", showBackground = true)
@Composable
private fun PerspectiveContentPreview() {
    PickeTheme {
        val perspectives = flowOf(PagingData.from(DummyData.dummyPerspectives))
            .collectAsLazyPagingItems()

        PerspectiveContent(
            uiState = PerspectiveUiState(
                isLoading = false,
                battle = DummyData.dummyPerspectiveBattle
            ),
            perspectives = perspectives,
            inputFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}

@Preview(name = "클래스 커스텀 배틀", showBackground = true)
@Composable
private fun PerspectiveContentClassPreview() {
    PickeTheme {
        val perspectives = flowOf(PagingData.from(DummyData.dummyPerspectives))
            .collectAsLazyPagingItems()

        PerspectiveContent(
            uiState = PerspectiveUiState(
                isClassBattle = true,
                isLoading = false,
                battle = DummyData.dummyPerspectiveBattle,
                classSetting = DummyData.dummyPerspectiveClassSetting
            ),
            perspectives = perspectives,
            inputFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}