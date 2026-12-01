package com.picke.presentation.ui.perspective

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeEmptyState
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickePullToRefreshBox
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.perspective.component.PerspectiveItemCard
import com.picke.presentation.ui.perspective.component.PerspectiveOpinionBadge
import com.picke.presentation.ui.perspective.component.PerspectiveRatioBar
import com.picke.presentation.ui.perspective.component.PerspectiveSkeleton
import com.picke.presentation.ui.perspective.component.PerspectiveStatsOption
import com.picke.presentation.ui.perspective.model.PerspectiveUiAction
import com.picke.presentation.ui.perspective.model.PerspectiveUiEvent
import com.picke.presentation.ui.perspective.model.PerspectiveUiModel
import com.picke.presentation.ui.perspective.model.PerspectiveUiState
import com.picke.presentation.ui.perspective.model.PerspectiveVoteOptionUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.comment_empty_all
import com.picke.resources.comment_perspective_title
import com.picke.resources.toast_load_failed
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private const val STATS_OPTION_COUNT = 2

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

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                PerspectiveUiEvent.NavigateBack -> onNavigateBack()

                PerspectiveUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))
            }
        }
    }

    PerspectiveContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun PerspectiveContent(
    uiState: PerspectiveUiState,
    onAction: (PerspectiveUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    val defaultTitle = stringResource(Res.string.comment_perspective_title)

    val voteOptions = uiState.voteOptions

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PickeTopAppBar(
            backgroundColor = backgroundColor,
            title = PickeTopAppBarTitle.Center(uiState.battleTitle.ifBlank { defaultTitle }),
            onBackClick = { onAction(PerspectiveUiAction.BackClick) }
        )

        if (uiState.isLoading) {
            PerspectiveSkeleton(modifier = Modifier.weight(1f))
        } else if (voteOptions != null) {
            PerspectiveStatsSection(
                voteOptions = voteOptions,
                opinionChanged = uiState.opinionChanged
            )

            PerspectiveListSection(
                perspectives = uiState.perspectives,
                myReviewingPerspective = uiState.myReviewingPerspective,
                isRefreshing = uiState.isRefreshing,
                isListLoading = uiState.isListLoading,
                onRefresh = { onAction(PerspectiveUiAction.Refresh) },
                onListEndReach = { onAction(PerspectiveUiAction.ListEndReach) },
                modifier = Modifier.weight(1f)
            )
        } else {
            PickeLoadFailedSection(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(SpacingTokens.s16)
            )
        }
    }
}

@Composable
private fun PerspectiveStatsSection(
    voteOptions: List<PerspectiveVoteOptionUiModel>,
    opinionChanged: Boolean,
    modifier: Modifier = Modifier
) {
    if (voteOptions.size < STATS_OPTION_COUNT) return

    val leftOption = voteOptions.first()
    val rightOption = voteOptions.last()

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
            PerspectiveOpinionBadge(opinionChanged = opinionChanged)
            PerspectiveRatioBar(ratio = leftOption.ratio)
        }

        PerspectiveStatsOption(option = rightOption)
    }
}

@Composable
private fun PerspectiveListSection(
    perspectives: List<PerspectiveUiModel>,
    myReviewingPerspective: PerspectiveUiModel?,
    isRefreshing: Boolean,
    isListLoading: Boolean,
    onRefresh: () -> Unit,
    onListEndReach: () -> Unit,
    modifier: Modifier = Modifier
) {
    PickePullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            if (myReviewingPerspective != null) {
                item {
                    PerspectiveItemCard(item = myReviewingPerspective)
                }
            }

            if (perspectives.isEmpty() && myReviewingPerspective == null) {
                item {
                    PickeEmptyState(
                        message = stringResource(Res.string.comment_empty_all),
                        modifier = Modifier.fillParentMaxSize()
                    )
                }
            }

            itemsIndexed(
                items = perspectives,
                key = { _, item -> item.perspectiveId }
            ) { index, item ->
                PerspectiveItemCard(item = item)

                if (index == perspectives.lastIndex) {
                    LaunchedEffect(item.perspectiveId) {
                        onListEndReach()
                    }
                }
            }

            if (isListLoading) {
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
                battleTitle = "원가 18만 원 명품은 사기다",
                opinionChanged = true,
                voteOptions = DummyData.dummyVoteOptions,
                perspectives = DummyData.dummyPerspectives
            ),
            onAction = {}
        )
    }
}