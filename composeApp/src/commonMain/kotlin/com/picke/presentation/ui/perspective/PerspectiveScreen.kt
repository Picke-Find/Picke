package com.picke.presentation.ui.perspective

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.CircularProgressIndicator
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
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeCommentInput
import com.picke.presentation.ui.component.PickeEmptyState
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickePullToRefreshBox
import com.picke.presentation.ui.component.PickeSortFilterChip
import com.picke.presentation.ui.component.PickeTabBar
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.component.dialog.PickeConfirmDialog
import com.picke.presentation.ui.perspective.component.PerspectiveItemCard
import com.picke.presentation.ui.perspective.component.PerspectiveListSkeleton
import com.picke.presentation.ui.perspective.component.PerspectiveOpinionBadge
import com.picke.presentation.ui.perspective.component.PerspectiveRatioBar
import com.picke.presentation.ui.perspective.component.PerspectiveSkeleton
import com.picke.presentation.ui.perspective.component.PerspectiveStatsOption
import com.picke.presentation.ui.perspective.model.PerspectiveBattleUiModel
import com.picke.presentation.ui.perspective.model.PerspectiveListUiModel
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
import com.picke.resources.comment_delete_confirm
import com.picke.resources.comment_empty_all
import com.picke.resources.comment_empty_option
import com.picke.resources.comment_input_hint_edit
import com.picke.resources.comment_input_hint_perspective
import com.picke.resources.comment_perspective_delete_message
import com.picke.resources.comment_perspective_title
import com.picke.resources.comment_sort_latest
import com.picke.resources.comment_sort_popular
import com.picke.resources.comment_tab_all
import com.picke.resources.toast_action_failed
import com.picke.resources.toast_load_failed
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
    modifier: Modifier = Modifier,
    viewModel: PerspectiveViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val focusManager = LocalFocusManager.current
    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                PerspectiveUiEvent.NavigateBack -> onNavigateBack()

                PerspectiveUiEvent.ShowLoadFailedToast -> {
                    toastState.show(getString(Res.string.toast_load_failed))
                }

                PerspectiveUiEvent.ShowActionFailedToast -> {
                    toastState.show(getString(Res.string.toast_action_failed))
                }

                PerspectiveUiEvent.HideKeyboard -> focusManager.clearFocus()
            }
        }
    }

    PerspectiveContent(
        uiState = uiState,
        inputFieldState = viewModel.inputFieldState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun PerspectiveContent(
    uiState: PerspectiveUiState,
    inputFieldState: TextFieldState,
    onAction: (PerspectiveUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    val defaultTitle = stringResource(Res.string.comment_perspective_title)

    val battle = uiState.battle
    val battleTitle = battle?.battleTitle ?: ""
    val title = battleTitle.ifBlank { defaultTitle }
    val list = uiState.selectedList
    val selectedOption = battle?.voteOptions?.find { it.optionId == uiState.selectedOptionId }
    val listStates = remember(uiState.sort) { mutableMapOf<Long?, LazyListState>() }
    val listState = listStates.getOrPut(uiState.selectedOptionId) { LazyListState() }
    val emptyMessage = if (selectedOption != null) {
        stringResource(Res.string.comment_empty_option, selectedOption.title)
    } else {
        stringResource(Res.string.comment_empty_all)
    }
    val inputHint = if (uiState.editingPerspectiveId != null) {
        stringResource(Res.string.comment_input_hint_edit)
    } else {
        stringResource(Res.string.comment_input_hint_perspective)
    }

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
                onBackClick = { onAction(PerspectiveUiAction.BackClick) }
            )
        },
        bottomBar = {
            PickeCommentInput(
                textFieldState = inputFieldState,
                hintText = inputHint,
                onSubmit = {
                    onAction(PerspectiveUiAction.SubmitClick(inputFieldState.text.toString()))
                },
                editingId = uiState.editingPerspectiveId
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
            if (uiState.isLoading) {
                PerspectiveSkeleton(modifier = Modifier.weight(1f))
            } else if (battle != null) {
                PerspectiveStatsSection(battle = battle)

                PerspectiveFilterSection(
                    voteOptions = battle.voteOptions,
                    selectedOption = selectedOption,
                    selectedSort = uiState.sort,
                    onOptionSelect = { optionId ->
                        onAction(PerspectiveUiAction.OptionTabSelect(optionId))
                    },
                    onSortSelect = { sort -> onAction(PerspectiveUiAction.SortSelect(sort)) }
                )

                if (list.isLoading && list.perspectives.isEmpty()) {
                    PerspectiveListSkeleton(modifier = Modifier.weight(1f))
                } else {
                    PerspectiveListSection(
                        list = list,
                        myReviewingPerspective = uiState.myReviewingPerspective,
                        emptyMessage = emptyMessage,
                        isRefreshing = uiState.isRefreshing,
                        listState = listState,
                        onRefresh = { onAction(PerspectiveUiAction.Refresh) },
                        onListEndReach = { onAction(PerspectiveUiAction.ListEndReach) },
                        onEditClick = { item ->
                            onAction(
                                PerspectiveUiAction.EditClick(item.perspectiveId, item.content)
                            )
                        },
                        onDeleteClick = { perspectiveId ->
                            onAction(PerspectiveUiAction.DeleteClick(perspectiveId))
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                PickeLoadFailedSection(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(SpacingTokens.s16)
                )
            }
        }
    }

    if (uiState.deletingPerspectiveId != null) {
        PickeConfirmDialog(
            message = stringResource(Res.string.comment_perspective_delete_message),
            onConfirm = { onAction(PerspectiveUiAction.DeleteConfirm) },
            onDismiss = { onAction(PerspectiveUiAction.DeleteDismiss) },
            confirmText = stringResource(Res.string.comment_delete_confirm)
        )
    }
}

@Composable
private fun PerspectiveStatsSection(
    battle: PerspectiveBattleUiModel,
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
        PerspectiveStatsOption(option = leftOption)

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = PerspectiveScreenDimens.statsBadgeTopPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PerspectiveOpinionBadge(opinionChanged = battle.opinionChanged)
            PerspectiveRatioBar(ratio = leftOption.ratio)
        }

        PerspectiveStatsOption(option = rightOption)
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

    Column(modifier = modifier) {
        PickeTabBar(
            tabs = tabs,
            selectedTab = selectedOption?.title ?: allTabTitle,
            onTabSelected = { tab -> onOptionSelect(voteOptions.find { it.title == tab }?.optionId) },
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
    list: PerspectiveListUiModel,
    myReviewingPerspective: PerspectiveUiModel?,
    emptyMessage: String,
    isRefreshing: Boolean,
    listState: LazyListState,
    onRefresh: () -> Unit,
    onListEndReach: () -> Unit,
    onEditClick: (PerspectiveUiModel) -> Unit,
    onDeleteClick: (Long) -> Unit,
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
                        onEditClick = { onEditClick(myReviewingPerspective) },
                        onDeleteClick = { onDeleteClick(myReviewingPerspective.perspectiveId) }
                    )
                }
            }

            if (list.perspectives.isEmpty() && myReviewingPerspective == null) {
                item {
                    PickeEmptyState(
                        message = emptyMessage,
                        modifier = Modifier.fillParentMaxSize()
                    )
                }
            }

            itemsIndexed(
                items = list.perspectives,
                key = { _, item -> item.perspectiveId }
            ) { index, item ->
                PerspectiveItemCard(
                    item = item,
                    onEditClick = { onEditClick(item) },
                    onDeleteClick = { onDeleteClick(item.perspectiveId) }
                )

                if (index == list.perspectives.lastIndex) {
                    LaunchedEffect(item.perspectiveId, list.nextCursor) {
                        onListEndReach()
                    }
                }
            }

            if (list.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(SpacingTokens.s16),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = PickeTheme.colors.primary900)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PerspectiveContentPreview() {
    PickeTheme {
        PerspectiveContent(
            uiState = PerspectiveUiState(
                isLoading = false,
                battle = PerspectiveBattleUiModel(
                    battleTitle = "원가 18만 원 명품은 사기다",
                    opinionChanged = true,
                    voteOptions = DummyData.dummyVoteOptions
                ),
                lists = mapOf(null to PerspectiveListUiModel(DummyData.dummyPerspectives))
            ),
            inputFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}