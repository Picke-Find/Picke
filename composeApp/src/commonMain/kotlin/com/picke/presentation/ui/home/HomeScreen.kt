package com.picke.presentation.ui.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeAlarmButton
import com.picke.presentation.ui.component.PickeEmptyState
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickePullToRefreshBox
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.home.component.BestBattleRankItem
import com.picke.presentation.ui.home.component.EditorPickCard
import com.picke.presentation.ui.home.component.HomeBestCommentItem
import com.picke.presentation.ui.home.component.HomeSectionEmpty
import com.picke.presentation.ui.home.component.HomeSectionHeader
import com.picke.presentation.ui.home.component.HomeSkeleton
import com.picke.presentation.ui.home.component.NewBattleCard
import com.picke.presentation.ui.home.component.TrendingBattleCard
import com.picke.presentation.ui.home.component.attendance.AttendanceCheckBottomSheet
import com.picke.presentation.ui.home.model.HomeBestBattleUiModel
import com.picke.presentation.ui.home.model.HomeBestCommentUiModel
import com.picke.presentation.ui.home.model.HomeEditorPickUiModel
import com.picke.presentation.ui.home.model.HomeNewBattleUiModel
import com.picke.presentation.ui.home.model.HomeTrendingBattleUiModel
import com.picke.presentation.ui.home.model.HomeUiAction
import com.picke.presentation.ui.home.model.HomeUiEvent
import com.picke.presentation.ui.home.model.HomeUiState
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.home_best_comment_empty
import com.picke.resources.home_editor_pick
import com.picke.resources.home_editor_pick_page_total
import com.picke.resources.home_empty
import com.picke.resources.home_highlight_battle
import com.picke.resources.home_highlight_comment
import com.picke.resources.home_section_best
import com.picke.resources.home_section_best_comment
import com.picke.resources.home_section_new
import com.picke.resources.home_section_trending
import com.picke.resources.home_trending_empty
import com.picke.resources.toast_load_failed
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Duration.Companion.milliseconds

private object HomeScreenDimens {
    val pageCounterCornerRadius = 12.dp
    val trendingEmptyWidth = 220.dp
    val trendingEmptyHeight = 274.dp
    val bestCommentEmptyHeight = 99.dp
}

private const val EDITOR_PICK_AUTO_SCROLL_MILLIS = 3000
private const val EDITOR_PICK_SCROLL_ANIMATION_MILLIS = 600
private const val PAGE_COUNTER_BACKGROUND_ALPHA = 0.8f
private const val PAGE_TOTAL_ALPHA = 0.6f

@Composable
fun HomeScreen(
    onNavigateToBattle: (Long) -> Unit,
    onNavigateToAlarm: () -> Unit,
    modifier: Modifier = Modifier,
    tabReselectEvents: Flow<Unit> = emptyFlow(),
    isAttendanceSheetDeferred: Boolean = false,
    viewModel: HomeViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                HomeUiEvent.NavigateToAlarm -> onNavigateToAlarm()

                is HomeUiEvent.NavigateToBattle -> onNavigateToBattle(event.battleId)

                HomeUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))
            }
        }
    }

    HomeContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        tabReselectEvents = tabReselectEvents,
        isAttendanceSheetDeferred = isAttendanceSheetDeferred,
        modifier = modifier
    )
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    onAction: (HomeUiAction) -> Unit,
    tabReselectEvents: Flow<Unit>,
    isAttendanceSheetDeferred: Boolean,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    val scrollState = rememberScrollState()

    val editorPicks = uiState.editorPicks

    LaunchedEffect(tabReselectEvents) {
        tabReselectEvents.collect { scrollState.animateScrollTo(0) }
    }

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
                    onClick = { onAction(HomeUiAction.AlarmClick) }
                )
            }
        )

        PickePullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { onAction(HomeUiAction.Refresh) },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when {
                uiState.isLoading && editorPicks == null -> {
                    HomeSkeleton(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                    )
                }

                editorPicks != null -> {
                    if (uiState.isContentEmpty) {
                        HomeEmptySection(modifier = Modifier.fillMaxSize())
                    } else {
                        HomeBodySection(
                            editorPicks = editorPicks,
                            trendingBattles = uiState.trendingBattles,
                            bestBattles = uiState.bestBattles,
                            bestComments = uiState.bestComments,
                            newBattles = uiState.newBattles,
                            onBattleClick = { battleId ->
                                onAction(HomeUiAction.BattleClick(battleId))
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(scrollState)
                        )
                    }
                }

                else -> HomeLoadFailedSection(modifier = Modifier.fillMaxSize())
            }
        }
    }

    val attendance = uiState.attendance
    if (attendance != null && !isAttendanceSheetDeferred) {
        AttendanceCheckBottomSheet(
            attendance = attendance,
            onDismiss = { onAction(HomeUiAction.AttendanceSheetDismiss) }
        )
    }
}

@Composable
private fun HomeBodySection(
    editorPicks: List<HomeEditorPickUiModel>,
    trendingBattles: List<HomeTrendingBattleUiModel>,
    bestBattles: List<HomeBestBattleUiModel>,
    bestComments: List<HomeBestCommentUiModel>,
    newBattles: List<HomeNewBattleUiModel>,
    onBattleClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        if (editorPicks.isNotEmpty()) {
            EditorPickSection(
                items = editorPicks,
                onItemClick = onBattleClick
            )
            Spacer(modifier = Modifier.height(SpacingTokens.s24))
        }

        TrendingBattleSection(
            items = trendingBattles,
            onItemClick = onBattleClick
        )

        Spacer(modifier = Modifier.height(SpacingTokens.s40))
        if (bestBattles.isNotEmpty()) {
            BestBattleSection(
                items = bestBattles,
                onItemClick = onBattleClick
            )
            Spacer(modifier = Modifier.height(SpacingTokens.s32))
        }

        BestCommentSection(
            items = bestComments,
            onItemClick = onBattleClick
        )

        Spacer(modifier = Modifier.height(SpacingTokens.s32))
        if (newBattles.isNotEmpty()) {
            NewBattleSection(
                items = newBattles,
                onItemClick = onBattleClick
            )
        }
        Spacer(modifier = Modifier.height(SpacingTokens.s40))
    }
}

@Composable
private fun EditorPickSection(
    items: List<HomeEditorPickUiModel>,
    onItemClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    // TODO: 토큰 동기화 - 에디터 픽 배너 검정(#000000)
    val bannerBlack = PickeTheme.colors.gray900
    // TODO: 토큰 동기화 - 에디터 픽 배너 흰색(#FFFFFF)
    val bannerWhite = PickeTheme.colors.textInverse

    val pageTotalText = stringResource(Res.string.home_editor_pick_page_total, items.size)

    val pagerState = rememberPagerState(pageCount = { items.size })

    val pageTotalColor = PickeTheme.colors.surfaceBeigeDefault.copy(alpha = PAGE_TOTAL_ALPHA)
    val pageCounterText = buildAnnotatedString {
        withStyle(style = SpanStyle(color = bannerWhite, fontWeight = FontWeight.Bold)) {
            append((pagerState.currentPage + 1).toString())
        }
        withStyle(style = SpanStyle(color = pageTotalColor)) {
            append(pageTotalText)
        }
    }

    LaunchedEffect(pagerState, items.size) {
        if (items.size <= 1) return@LaunchedEffect
        while (true) {
            delay(EDITOR_PICK_AUTO_SCROLL_MILLIS.milliseconds)
            val nextPage = (pagerState.currentPage + 1) % items.size
            pagerState.animateScrollToPage(
                page = nextPage,
                animationSpec = tween(
                    durationMillis = EDITOR_PICK_SCROLL_ANIMATION_MILLIS,
                    easing = FastOutSlowInEasing
                )
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(bannerBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SpacingTokens.s16),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(RadiusTokens.default),
                color = PickeTheme.colors.primary500
            ) {
                Text(
                    text = stringResource(Res.string.home_editor_pick),
                    modifier = Modifier.padding(
                        horizontal = SpacingTokens.s8,
                        vertical = SpacingTokens.s2
                    ),
                    color = PickeTheme.colors.secondary200,
                    style = PickeTheme.typography.captionMdSemiBold
                )
            }

            Surface(
                shape = RoundedCornerShape(HomeScreenDimens.pageCounterCornerRadius),
                color = PickeTheme.colors.textSubtler.copy(alpha = PAGE_COUNTER_BACKGROUND_ALPHA)
            ) {
                Text(
                    text = pageCounterText,
                    modifier = Modifier.padding(
                        horizontal = SpacingTokens.s8,
                        vertical = SpacingTokens.s2
                    ),
                    style = PickeTheme.typography.captionSmSemiBold
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            EditorPickCard(
                item = items[page],
                onClick = { onItemClick(items[page].battleId) }
            )
        }
    }
}

@Composable
private fun TrendingBattleSection(
    items: List<HomeTrendingBattleUiModel>,
    onItemClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HomeSectionHeader(
            title = stringResource(Res.string.home_section_trending),
            modifier = Modifier.padding(horizontal = SpacingTokens.s16),
            highlightText = stringResource(Res.string.home_highlight_battle)
        )

        if (items.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = SpacingTokens.s16),
                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
            ) {
                items(items) { item ->
                    TrendingBattleCard(
                        item = item,
                        onClick = { onItemClick(item.battleId) }
                    )
                }
            }
        } else {
            HomeSectionEmpty(
                message = stringResource(Res.string.home_trending_empty),
                modifier = Modifier
                    .padding(horizontal = SpacingTokens.s16)
                    .size(
                        width = HomeScreenDimens.trendingEmptyWidth,
                        height = HomeScreenDimens.trendingEmptyHeight
                    )
            )
        }
    }
}

@Composable
private fun BestBattleSection(
    items: List<HomeBestBattleUiModel>,
    onItemClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingTokens.s16)
    ) {
        HomeSectionHeader(
            title = stringResource(Res.string.home_section_best),
            highlightText = stringResource(Res.string.home_highlight_battle)
        )

        items.forEachIndexed { index, item ->
            BestBattleRankItem(
                item = item,
                rank = index + 1,
                onClick = { onItemClick(item.battleId) }
            )
        }
    }
}

@Composable
private fun BestCommentSection(
    items: List<HomeBestCommentUiModel>,
    onItemClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HomeSectionHeader(
            title = stringResource(Res.string.home_section_best_comment),
            modifier = Modifier.padding(horizontal = SpacingTokens.s16),
            highlightText = stringResource(Res.string.home_highlight_comment)
        )

        if (items.isNotEmpty()) {
            items.forEachIndexed { index, item ->
                HomeBestCommentItem(
                    item = item,
                    onClick = { onItemClick(item.battleId) }
                )
                if (index < items.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = SpacingTokens.s16),
                        thickness = ComponentNumberTokens.borderWidthRegular,
                        color = PickeTheme.colors.cardBaseBorderDefault
                    )
                }
            }
        } else {
            HomeSectionEmpty(
                message = stringResource(Res.string.home_best_comment_empty),
                modifier = Modifier
                    .padding(horizontal = SpacingTokens.s16)
                    .fillMaxWidth()
                    .height(HomeScreenDimens.bestCommentEmptyHeight)
            )
        }
    }
}

@Composable
private fun NewBattleSection(
    items: List<HomeNewBattleUiModel>,
    onItemClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingTokens.s16)
    ) {
        HomeSectionHeader(
            title = stringResource(Res.string.home_section_new),
            highlightText = stringResource(Res.string.home_highlight_battle)
        )

        items.forEach { item ->
            NewBattleCard(
                item = item,
                onClick = { onItemClick(item.battleId) }
            )
            Spacer(modifier = Modifier.height(SpacingTokens.s12))
        }
    }
}

@Composable
private fun HomeEmptySection(modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier) {
        item {
            PickeEmptyState(
                message = stringResource(Res.string.home_empty),
                modifier = Modifier.fillParentMaxSize()
            )
        }
    }
}

@Composable
private fun HomeLoadFailedSection(modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier) {
        item {
            Box(modifier = Modifier.padding(SpacingTokens.s16)) {
                PickeLoadFailedSection(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Preview(name = "모든 섹션", showBackground = true, heightDp = 2200)
@Composable
private fun HomeContentPreview() {
    PickeTheme {
        HomeContent(
            uiState = HomeUiState(
                isLoading = false,
                hasNewNotice = true,
                editorPicks = DummyData.dummyEditorPicks,
                trendingBattles = DummyData.dummyTrendingBattles,
                bestBattles = DummyData.dummyBestBattles,
                bestComments = DummyData.dummyBestComments,
                newBattles = DummyData.dummyNewBattles
            ),
            onAction = {},
            tabReselectEvents = emptyFlow(),
            isAttendanceSheetDeferred = false
        )
    }
}

@Preview(name = "일부 빈 목록", showBackground = true, heightDp = 2200)
@Composable
private fun HomeContentPartlyEmptyPreview() {
    PickeTheme {
        HomeContent(
            uiState = HomeUiState(
                isLoading = false,
                editorPicks = DummyData.dummyEditorPicks,
                trendingBattles = emptyList(),
                bestBattles = DummyData.dummyBestBattles,
                bestComments = emptyList(),
                newBattles = DummyData.dummyNewBattles
            ),
            onAction = {},
            tabReselectEvents = emptyFlow(),
            isAttendanceSheetDeferred = false
        )
    }
}

@Preview(name = "불러오기 실패", showBackground = true)
@Composable
private fun HomeContentLoadFailedPreview() {
    PickeTheme {
        HomeContent(
            uiState = HomeUiState(isLoading = false),
            onAction = {},
            tabReselectEvents = emptyFlow(),
            isAttendanceSheetDeferred = false
        )
    }
}