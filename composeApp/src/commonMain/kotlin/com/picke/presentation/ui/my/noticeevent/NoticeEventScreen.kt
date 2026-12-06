package com.picke.presentation.ui.my.noticeevent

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
import com.picke.presentation.ui.my.noticeevent.component.NoticeEventCard
import com.picke.presentation.ui.my.noticeevent.component.NoticeEventSkeleton
import com.picke.presentation.ui.my.noticeevent.component.NoticeEventTabBar
import com.picke.presentation.ui.my.noticeevent.model.NoticeEventTab
import com.picke.presentation.ui.my.noticeevent.model.NoticeEventUiAction
import com.picke.presentation.ui.my.noticeevent.model.NoticeEventUiEvent
import com.picke.presentation.ui.my.noticeevent.model.NoticeEventUiModel
import com.picke.presentation.ui.my.noticeevent.model.NoticeEventUiState
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.explore_empty
import com.picke.resources.notice_event_tab_event
import com.picke.resources.notice_event_tab_notice
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NoticeEventScreen(
    onNavigateBack: () -> Unit,
    onNavigateToNoticeEventDetail: (NoticeEventTab, Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NoticeEventViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val noticeEvents = viewModel.noticeEvents.collectAsLazyPagingItems()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                NoticeEventUiEvent.NavigateBack -> onNavigateBack()

                is NoticeEventUiEvent.NavigateToNoticeEventDetail -> {
                    onNavigateToNoticeEventDetail(event.tab, event.notificationId)
                }
            }
        }
    }

    NoticeEventContent(
        uiState = uiState,
        noticeEvents = noticeEvents,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun NoticeEventContent(
    uiState: NoticeEventUiState,
    noticeEvents: LazyPagingItems<NoticeEventUiModel>,
    onAction: (NoticeEventUiAction) -> Unit,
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
            title = PickeTopAppBarTitle.Center(stringResource(uiState.selectedTab.titleRes())),
            onBackClick = { onAction(NoticeEventUiAction.BackClick) },
            titleColor = PickeTheme.colors.textSubtler
        )

        NoticeEventTabBar(
            selectedTab = uiState.selectedTab,
            onTabSelect = { tab -> onAction(NoticeEventUiAction.TabSelect(tab)) }
        )

        NoticeEventListSection(
            noticeEvents = noticeEvents,
            isRefreshing = uiState.isRefreshing,
            onRefresh = { onAction(NoticeEventUiAction.Refresh) },
            onNoticeEventClick = { item -> onAction(NoticeEventUiAction.NoticeEventClick(item)) },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )
    }
}

@Composable
private fun NoticeEventListSection(
    noticeEvents: LazyPagingItems<NoticeEventUiModel>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onNoticeEventClick: (NoticeEventUiModel) -> Unit,
    modifier: Modifier = Modifier
) {
    PickePullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(SpacingTokens.s16),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
        ) {
            pagingItems(
                items = noticeEvents,
                skeleton = { NoticeEventSkeleton() },
                empty = {
                    PickeEmptyState(
                        message = stringResource(Res.string.explore_empty),
                        modifier = Modifier.fillParentMaxSize()
                    )
                }
            ) { item ->
                NoticeEventCard(
                    item = item,
                    onClick = { onNoticeEventClick(item) }
                )
            }
        }
    }
}

private fun NoticeEventTab.titleRes(): StringResource = when (this) {
    NoticeEventTab.NOTICE -> Res.string.notice_event_tab_notice
    NoticeEventTab.EVENT -> Res.string.notice_event_tab_event
}

@Preview(showBackground = true)
@Composable
private fun NoticeEventContentPreview() {
    PickeTheme {
        val noticeEvents = flowOf(PagingData.from(DummyData.dummyNoticeEvents))
            .collectAsLazyPagingItems()

        NoticeEventContent(
            uiState = NoticeEventUiState(selectedTab = NoticeEventTab.NOTICE),
            noticeEvents = noticeEvents,
            onAction = {}
        )
    }
}