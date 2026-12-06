package com.picke.presentation.ui.my.point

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
import com.picke.presentation.ui.component.PickeTopAppBarAction
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.component.dialog.PickeConfirmDialog
import com.picke.presentation.ui.component.dialog.PickeConfirmDialogStyle
import com.picke.presentation.ui.component.pagingItems
import com.picke.presentation.ui.my.point.component.PointHistoryCard
import com.picke.presentation.ui.my.point.component.PointSkeleton
import com.picke.presentation.ui.my.point.model.PointHistoryUiModel
import com.picke.presentation.ui.my.point.model.PointUiAction
import com.picke.presentation.ui.my.point.model.PointUiEvent
import com.picke.presentation.ui.my.point.model.PointUiState
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.ic_point
import com.picke.resources.point_empty
import com.picke.resources.point_proposal
import com.picke.resources.point_proposal_dialog_confirm
import com.picke.resources.point_proposal_dialog_dismiss
import com.picke.resources.point_proposal_dialog_message
import com.picke.resources.point_proposal_dialog_title
import com.picke.resources.point_title
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PointScreen(
    onNavigateBack: () -> Unit,
    onNavigateToBattleProposal: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PointViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val histories = viewModel.histories.collectAsLazyPagingItems()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                PointUiEvent.NavigateBack -> onNavigateBack()

                PointUiEvent.NavigateToBattleProposal -> onNavigateToBattleProposal()
            }
        }
    }

    PointContent(
        uiState = uiState,
        histories = histories,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun PointContent(
    uiState: PointUiState,
    histories: LazyPagingItems<PointHistoryUiModel>,
    onAction: (PointUiAction) -> Unit,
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
            title = PickeTopAppBarTitle.Center(stringResource(Res.string.point_title)),
            onBackClick = { onAction(PointUiAction.BackClick) },
            titleColor = PickeTheme.colors.textSubtler
        ) {
            PickeTopAppBarAction(
                icon = Res.drawable.ic_point,
                contentDescription = stringResource(Res.string.point_proposal),
                onClick = { onAction(PointUiAction.ProposalClick) },
                tint = PickeTheme.colors.colorIconPrimary
            )
        }

        PointListSection(
            histories = histories,
            isRefreshing = uiState.isRefreshing,
            onRefresh = { onAction(PointUiAction.Refresh) },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )
    }

    if (uiState.isProposalDialogVisible) {
        PickeConfirmDialog(
            message = stringResource(Res.string.point_proposal_dialog_message),
            onConfirm = { onAction(PointUiAction.ProposalDismiss) },
            onDismiss = { onAction(PointUiAction.ProposalConfirm) },
            title = stringResource(Res.string.point_proposal_dialog_title),
            confirmText = stringResource(Res.string.point_proposal_dialog_confirm),
            dismissText = stringResource(Res.string.point_proposal_dialog_dismiss),
            style = PickeConfirmDialogStyle.BODY_PRIMARY,
            onDismissRequest = { onAction(PointUiAction.ProposalDismiss) }
        )
    }
}

@Composable
private fun PointListSection(
    histories: LazyPagingItems<PointHistoryUiModel>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
        ) {
            pagingItems(
                items = histories,
                skeleton = { PointSkeleton() },
                empty = {
                    PickeEmptyState(
                        message = stringResource(Res.string.point_empty),
                        modifier = Modifier.fillParentMaxSize()
                    )
                }
            ) { item ->
                PointHistoryCard(item = item)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PointContentPreview() {
    PickeTheme {
        val histories = flowOf(PagingData.from(DummyData.dummyPointHistories))
            .collectAsLazyPagingItems()

        PointContent(
            uiState = PointUiState(isRefreshing = false),
            histories = histories,
            onAction = {}
        )
    }
}