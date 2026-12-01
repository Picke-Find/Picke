package com.picke.presentation.ui.battleentry

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.battleentry.model.BattleRoutingUiAction
import com.picke.presentation.ui.battleentry.model.BattleRoutingUiEvent
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.vote.component.VoteSkeleton
import com.picke.presentation.ui.vote.model.VoteType
import com.picke.presentation.ui.vote.model.voteScreenStyle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun BattleRoutingScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPreVote: (Long) -> Unit,
    onNavigateToPerspective: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BattleRoutingViewModel = koinViewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                BattleRoutingUiEvent.NavigateBack -> onNavigateBack()

                is BattleRoutingUiEvent.NavigateToPreVote -> onNavigateToPreVote(event.battleId)

                is BattleRoutingUiEvent.NavigateToPerspective -> onNavigateToPerspective(event.battleId)
            }
        }
    }

    BattleRoutingContent(
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun BattleRoutingContent(
    onAction: (BattleRoutingUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        VoteSkeleton(
            voteType = VoteType.PRE,
            modifier = Modifier.fillMaxSize()
        )

        PickeTopAppBar(
            backgroundColor = Color.Transparent,
            modifier = Modifier.statusBarsPadding(),
            onBackClick = { onAction(BattleRoutingUiAction.BackClick) },
            backIconColor = voteScreenStyle(VoteType.PRE).loadingBackIconColor
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BattleRoutingContentPreview() {
    PickeTheme {
        BattleRoutingContent(onAction = {})
    }
}