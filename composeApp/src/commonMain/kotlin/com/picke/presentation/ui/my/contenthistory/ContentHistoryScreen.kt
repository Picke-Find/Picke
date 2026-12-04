package com.picke.presentation.ui.my.contenthistory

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
import com.picke.presentation.ui.component.PickeTabBar
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.component.pagingItems
import com.picke.presentation.ui.my.contenthistory.component.ContentHistoryCard
import com.picke.presentation.ui.my.contenthistory.component.ContentHistorySkeleton
import com.picke.presentation.ui.my.contenthistory.model.ContentHistoryTab
import com.picke.presentation.ui.my.contenthistory.model.ContentHistoryUiAction
import com.picke.presentation.ui.my.contenthistory.model.ContentHistoryUiEvent
import com.picke.presentation.ui.my.contenthistory.model.ContentHistoryUiModel
import com.picke.presentation.ui.my.contenthistory.model.ContentHistoryUiState
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.content_history_empty_comment
import com.picke.resources.content_history_empty_like
import com.picke.resources.content_history_tab_comment
import com.picke.resources.content_history_tab_like
import com.picke.resources.my_menu_content
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ContentHistoryScreen(
    onNavigateBack: () -> Unit,
    onNavigateToComment: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ContentHistoryViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val histories = viewModel.histories.collectAsLazyPagingItems()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                ContentHistoryUiEvent.NavigateBack -> onNavigateBack()

                is ContentHistoryUiEvent.NavigateToComment -> onNavigateToComment(event.perspectiveId)
            }
        }
    }

    ContentHistoryContent(
        uiState = uiState,
        histories = histories,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun ContentHistoryContent(
    uiState: ContentHistoryUiState,
    histories: LazyPagingItems<ContentHistoryUiModel>,
    onAction: (ContentHistoryUiAction) -> Unit,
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
            title = PickeTopAppBarTitle.Center(stringResource(Res.string.my_menu_content)),
            onBackClick = { onAction(ContentHistoryUiAction.BackClick) },
            titleColor = PickeTheme.colors.textSubtler
        )

        ContentHistoryTabBar(
            selectedTab = uiState.selectedTab,
            onTabSelect = { tab -> onAction(ContentHistoryUiAction.TabSelect(tab)) }
        )

        ContentHistoryListSection(
            histories = histories,
            emptyMessage = stringResource(uiState.selectedTab.emptyMessageRes()),
            isRefreshing = uiState.isRefreshing,
            onRefresh = { onAction(ContentHistoryUiAction.Refresh) },
            onHistoryClick = { perspectiveId ->
                onAction(ContentHistoryUiAction.HistoryClick(perspectiveId))
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )
    }
}

@Composable
private fun ContentHistoryTabBar(
    selectedTab: ContentHistoryTab,
    onTabSelect: (ContentHistoryTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabTitles = ContentHistoryTab.entries.map { stringResource(it.titleRes()) }

    PickeTabBar(
        tabs = tabTitles,
        selectedTabIndex = selectedTab.ordinal,
        onTabSelected = { index -> onTabSelect(ContentHistoryTab.entries[index]) },
        modifier = modifier
    )
}

@Composable
private fun ContentHistoryListSection(
    histories: LazyPagingItems<ContentHistoryUiModel>,
    emptyMessage: String,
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
                skeleton = { ContentHistorySkeleton() },
                empty = {
                    PickeEmptyState(
                        message = emptyMessage,
                        modifier = Modifier.fillParentMaxSize()
                    )
                }
            ) { item ->
                ContentHistoryCard(
                    item = item,
                    onClick = { onHistoryClick(item.perspectiveId) }
                )
            }
        }
    }
}

private fun ContentHistoryTab.titleRes(): StringResource = when (this) {
    ContentHistoryTab.COMMENT -> Res.string.content_history_tab_comment

    ContentHistoryTab.LIKE -> Res.string.content_history_tab_like
}

private fun ContentHistoryTab.emptyMessageRes(): StringResource = when (this) {
    ContentHistoryTab.COMMENT -> Res.string.content_history_empty_comment

    ContentHistoryTab.LIKE -> Res.string.content_history_empty_like
}

@Preview(showBackground = true)
@Composable
private fun ContentHistoryContentPreview() {
    PickeTheme {
        val histories = flowOf(PagingData.from(DummyData.dummyContentHistories))
            .collectAsLazyPagingItems()

        ContentHistoryContent(
            uiState = ContentHistoryUiState(isRefreshing = false),
            histories = histories,
            onAction = {}
        )
    }
}