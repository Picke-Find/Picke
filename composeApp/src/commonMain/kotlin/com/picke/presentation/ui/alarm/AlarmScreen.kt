package com.picke.presentation.ui.alarm

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.picke.presentation.ui.alarm.component.AlarmCard
import com.picke.presentation.ui.alarm.component.AlarmSkeleton
import com.picke.presentation.ui.alarm.model.AlarmCategory
import com.picke.presentation.ui.alarm.model.AlarmUiAction
import com.picke.presentation.ui.alarm.model.AlarmUiEvent
import com.picke.presentation.ui.alarm.model.AlarmUiModel
import com.picke.presentation.ui.alarm.model.AlarmUiState
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeEmptyState
import com.picke.presentation.ui.component.PickeSortFilterChip
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.component.pagingItems
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.alarm
import com.picke.resources.alarm_category_all
import com.picke.resources.alarm_category_content
import com.picke.resources.alarm_category_event
import com.picke.resources.alarm_category_notice
import com.picke.resources.alarm_empty
import com.picke.resources.alarm_read_all
import com.picke.resources.toast_action_failed
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AlarmScreen(
    onNavigateBack: () -> Unit,
    onNavigateToBattle: (Long) -> Unit,
    onNavigateToComment: (Long, Long?) -> Unit,
    onNavigateToTodayBattle: () -> Unit,
    onNavigateToPoint: () -> Unit,
    onNavigateToNoticeEventDetail: (AlarmCategory, Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AlarmViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val alarms = viewModel.alarms.collectAsLazyPagingItems()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                AlarmUiEvent.NavigateBack -> onNavigateBack()

                is AlarmUiEvent.NavigateToBattle -> onNavigateToBattle(event.battleId)

                is AlarmUiEvent.NavigateToComment -> {
                    onNavigateToComment(event.perspectiveId, event.commentId)
                }

                AlarmUiEvent.NavigateToTodayBattle -> onNavigateToTodayBattle()

                AlarmUiEvent.NavigateToPoint -> onNavigateToPoint()

                is AlarmUiEvent.NavigateToNoticeEventDetail -> {
                    onNavigateToNoticeEventDetail(event.category, event.notificationId)
                }

                AlarmUiEvent.ShowActionFailedToast -> toastState.show(getString(Res.string.toast_action_failed))
            }
        }
    }

    AlarmContent(
        uiState = uiState,
        alarms = alarms,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun AlarmContent(
    uiState: AlarmUiState,
    alarms: LazyPagingItems<AlarmUiModel>,
    onAction: (AlarmUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PickeTopAppBar(
            backgroundColor = backgroundColor,
            title = PickeTopAppBarTitle.Center(stringResource(Res.string.alarm)),
            onBackClick = { onAction(AlarmUiAction.BackClick) },
            titleColor = PickeTheme.colors.textSubtler,
            actions = {
                Text(
                    text = stringResource(Res.string.alarm_read_all),
                    modifier = Modifier
                        .clickable(
                            interactionSource = null,
                            indication = null,
                            onClick = { onAction(AlarmUiAction.ReadAllClick) }
                        )
                        .padding(end = SpacingTokens.s16),
                    color = PickeTheme.colors.colorTextMuted,
                    style = PickeTheme.typography.bodySmRegular
                )
            }
        )

        AlarmCategorySection(
            selectedCategory = uiState.selectedCategory,
            onCategorySelect = { category -> onAction(AlarmUiAction.CategorySelect(category)) }
        )

        AlarmListSection(
            alarms = alarms,
            onAlarmClick = { item -> onAction(AlarmUiAction.AlarmClick(item)) },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )
    }
}

@Composable
private fun AlarmCategorySection(
    selectedCategory: AlarmCategory,
    onCategorySelect: (AlarmCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingTokens.s16, vertical = SpacingTokens.s20),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
    ) {
        AlarmCategory.entries.forEach { category ->
            PickeSortFilterChip(
                text = stringResource(category.labelRes()),
                isSelected = category == selectedCategory,
                onClick = { onCategorySelect(category) }
            )
        }
    }
}

@Composable
private fun AlarmListSection(
    alarms: LazyPagingItems<AlarmUiModel>,
    onAlarmClick: (AlarmUiModel) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = SpacingTokens.s16, vertical = SpacingTokens.s8),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
    ) {
        pagingItems(
            items = alarms,
            skeleton = { AlarmSkeleton() },
            empty = {
                PickeEmptyState(
                    message = stringResource(Res.string.alarm_empty),
                    modifier = Modifier.fillParentMaxSize()
                )
            }
        ) { item ->
            AlarmCard(
                item = item,
                onClick = { onAlarmClick(item) }
            )
        }
    }
}

private fun AlarmCategory.labelRes(): StringResource = when (this) {
    AlarmCategory.ALL -> Res.string.alarm_category_all
    AlarmCategory.CONTENT -> Res.string.alarm_category_content
    AlarmCategory.NOTICE -> Res.string.alarm_category_notice
    AlarmCategory.EVENT -> Res.string.alarm_category_event
}

@Preview(showBackground = true)
@Composable
private fun AlarmContentPreview() {
    PickeTheme {
        val alarms = flowOf(PagingData.from(DummyData.dummyAlarms))
            .collectAsLazyPagingItems()

        AlarmContent(
            uiState = AlarmUiState(),
            alarms = alarms,
            onAction = {}
        )
    }
}