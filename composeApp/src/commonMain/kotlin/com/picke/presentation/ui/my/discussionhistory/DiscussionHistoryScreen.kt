package com.picke.presentation.ui.my.discussionhistory

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.picke.presentation.ui.component.PickeEmptyState
import com.picke.presentation.ui.component.PickePullToRefreshBox
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.component.pagingItems
import com.picke.presentation.ui.my.discussionhistory.component.DiscussionHistoryCard
import com.picke.presentation.ui.my.discussionhistory.component.DiscussionHistorySkeleton
import com.picke.presentation.ui.my.discussionhistory.model.DiscussionHistoryUiAction
import com.picke.presentation.ui.my.discussionhistory.model.DiscussionHistoryUiEvent
import com.picke.presentation.ui.my.discussionhistory.model.DiscussionHistoryUiModel
import com.picke.presentation.ui.my.discussionhistory.model.DiscussionHistoryUiState
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.discussion_history_empty
import com.picke.resources.my_menu_discussion
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DiscussionHistoryScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPerspective: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DiscussionHistoryViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val histories = viewModel.histories.collectAsLazyPagingItems()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                DiscussionHistoryUiEvent.NavigateBack -> onNavigateBack()

                is DiscussionHistoryUiEvent.NavigateToPerspective -> onNavigateToPerspective(event.battleId)
            }
        }
    }

    DiscussionHistoryContent(
        uiState = uiState,
        histories = histories,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun DiscussionHistoryContent(
    uiState: DiscussionHistoryUiState,
    histories: LazyPagingItems<DiscussionHistoryUiModel>,
    onAction: (DiscussionHistoryUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        PickeTopAppBar(
            backgroundColor = backgroundColor,
            title = PickeTopAppBarTitle.Center(stringResource(Res.string.my_menu_discussion)),
            onBackClick = { onAction(DiscussionHistoryUiAction.BackClick) },
            titleColor = PickeTheme.colors.textSubtler
        )

        DiscussionHistoryListSection(
            histories = histories,
            isRefreshing = uiState.isRefreshing,
            onRefresh = { onAction(DiscussionHistoryUiAction.Refresh) },
            onHistoryClick = { battleId -> onAction(DiscussionHistoryUiAction.HistoryClick(battleId)) },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )
    }
}

@Composable
private fun DiscussionHistoryListSection(
    histories: LazyPagingItems<DiscussionHistoryUiModel>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onHistoryClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    PickePullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = SpacingTokens.s16,
                top = SpacingTokens.s20,
                end = SpacingTokens.s16,
                bottom = SpacingTokens.s20
            ),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
        ) {
            pagingItems(
                items = histories,
                skeleton = { DiscussionHistorySkeleton() },
                empty = {
                    PickeEmptyState(
                        message = stringResource(Res.string.discussion_history_empty),
                        modifier = Modifier.fillParentMaxSize()
                    )
                }
            ) { item ->
                DiscussionHistoryCard(
                    item = item,
                    onClick = { onHistoryClick(item.battleId) }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DiscussionHistoryContentPreview() {
    PickeTheme {
        val histories = flowOf(PagingData.from(DummyData.dummyDiscussionHistories))
            .collectAsLazyPagingItems()

        DiscussionHistoryContent(
            uiState = DiscussionHistoryUiState(isRefreshing = false),
            histories = histories,
            onAction = {}
        )
    }
}