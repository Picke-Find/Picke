package com.picke.presentation.ui.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.picke.presentation.ui.component.PickeAlarmButton
import com.picke.presentation.ui.component.PickeEmptyState
import com.picke.presentation.ui.component.PickePullToRefreshBox
import com.picke.presentation.ui.component.PickeSortFilterChip
import com.picke.presentation.ui.component.PickeTabBar
import com.picke.presentation.ui.component.PickeTabBarSize
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.component.pagingItems
import com.picke.presentation.ui.explore.component.ExploreCard
import com.picke.presentation.ui.explore.component.ExploreSkeleton
import com.picke.presentation.ui.explore.model.ExploreCategory
import com.picke.presentation.ui.explore.model.ExploreSort
import com.picke.presentation.ui.explore.model.ExploreUiAction
import com.picke.presentation.ui.explore.model.ExploreUiEvent
import com.picke.presentation.ui.explore.model.ExploreUiModel
import com.picke.presentation.ui.explore.model.ExploreUiState
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.comment_sort_latest
import com.picke.resources.comment_sort_popular
import com.picke.resources.explore_category_all
import com.picke.resources.explore_category_art
import com.picke.resources.explore_category_history
import com.picke.resources.explore_category_literature
import com.picke.resources.explore_category_philosophy
import com.picke.resources.explore_category_science
import com.picke.resources.explore_category_society
import com.picke.resources.explore_empty
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ExploreScreen(
    onNavigateToBattle: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExploreViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val battles = viewModel.battles.collectAsLazyPagingItems()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is ExploreUiEvent.NavigateToBattle -> onNavigateToBattle(event.battleId)
            }
        }
    }

    ExploreContent(
        uiState = uiState,
        battles = battles,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun ExploreContent(
    uiState: ExploreUiState,
    battles: LazyPagingItems<ExploreUiModel>,
    onAction: (ExploreUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.colorBackgroundWhite

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        PickeTopAppBar(
            backgroundColor = backgroundColor,
            title = PickeTopAppBarTitle.Logo,
            actions = {
                PickeAlarmButton(
                    hasNewNotice = uiState.hasNewNotice,
                    onClick = {}
                )
            }
        )

        ExploreFilterSection(
            selectedCategory = uiState.selectedCategory,
            selectedSort = uiState.sort,
            onCategorySelect = { category -> onAction(ExploreUiAction.CategorySelect(category)) },
            onSortSelect = { sort -> onAction(ExploreUiAction.SortSelect(sort)) }
        )

        ExploreListSection(
            battles = battles,
            isRefreshing = uiState.isRefreshing,
            onRefresh = { onAction(ExploreUiAction.Refresh) },
            onBattleClick = { battleId -> onAction(ExploreUiAction.BattleClick(battleId)) },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )
    }
}

@Composable
private fun ExploreFilterSection(
    selectedCategory: ExploreCategory,
    selectedSort: ExploreSort,
    onCategorySelect: (ExploreCategory) -> Unit,
    onSortSelect: (ExploreSort) -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryTitles = ExploreCategory.entries.associateWith { stringResource(it.titleRes()) }

    Column(modifier = modifier) {
        PickeTabBar(
            tabs = categoryTitles.values.toList(),
            selectedTab = categoryTitles.getValue(selectedCategory),
            onTabSelected = { tab ->
                val category = categoryTitles.entries.find { it.value == tab }?.key
                if (category != null) onCategorySelect(category)
            },
            modifier = Modifier.padding(horizontal = SpacingTokens.s16),
            size = PickeTabBarSize.SMALL
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PickeTheme.colors.beige50)
                .padding(SpacingTokens.s16),
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
        ) {
            ExploreSort.entries.forEach { sort ->
                val labelRes = when (sort) {
                    ExploreSort.POPULAR -> Res.string.comment_sort_popular

                    ExploreSort.LATEST -> Res.string.comment_sort_latest
                }

                PickeSortFilterChip(
                    text = stringResource(labelRes),
                    isSelected = sort == selectedSort,
                    onClick = { onSortSelect(sort) }
                )
            }
        }

        HorizontalDivider(
            thickness = ComponentNumberTokens.borderWidthRegular,
            color = PickeTheme.colors.colorBorderBeige
        )
    }
}

@Composable
private fun ExploreListSection(
    battles: LazyPagingItems<ExploreUiModel>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onBattleClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    PickePullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.background(PickeTheme.colors.beige50)
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            pagingItems(
                items = battles,
                skeleton = { ExploreSkeleton() },
                empty = {
                    PickeEmptyState(
                        message = stringResource(Res.string.explore_empty),
                        modifier = Modifier.fillParentMaxSize()
                    )
                }
            ) { item ->
                ExploreCard(
                    item = item,
                    onClick = { onBattleClick(item.battleId) }
                )
            }
        }
    }
}

private fun ExploreCategory.titleRes(): StringResource = when (this) {
    ExploreCategory.ALL -> Res.string.explore_category_all

    ExploreCategory.PHILOSOPHY -> Res.string.explore_category_philosophy

    ExploreCategory.LITERATURE -> Res.string.explore_category_literature

    ExploreCategory.ART -> Res.string.explore_category_art

    ExploreCategory.SCIENCE -> Res.string.explore_category_science

    ExploreCategory.SOCIETY -> Res.string.explore_category_society

    ExploreCategory.HISTORY -> Res.string.explore_category_history
}

@Preview(showBackground = true)
@Composable
private fun ExploreScreenPreview() {
    PickeTheme {
        val battles = flowOf(PagingData.from(DummyData.dummyExploreBattles))
            .collectAsLazyPagingItems()

        ExploreContent(
            uiState = ExploreUiState(hasNewNotice = true),
            battles = battles,
            onAction = {}
        )
    }
}