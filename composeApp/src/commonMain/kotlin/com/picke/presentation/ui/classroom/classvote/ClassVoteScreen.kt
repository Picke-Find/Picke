package com.picke.presentation.ui.classroom.classvote

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteUiAction
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteUiEvent
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteUiModel
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteUiState
import com.picke.presentation.ui.classroom.component.rememberClassDeadlineText
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.vote.VoteContent
import com.picke.presentation.ui.vote.model.VoteClassInfoUiModel
import com.picke.presentation.ui.vote.model.VoteType
import com.picke.presentation.ui.vote.model.VoteUiAction
import com.picke.presentation.ui.vote.model.VoteUiState
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.class_deadline_until
import com.picke.resources.toast_action_failed
import com.picke.resources.toast_load_failed
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ClassVoteScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPerspective: (battleId: Long, classId: Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ClassVoteViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                ClassVoteUiEvent.NavigateBack -> onNavigateBack()

                is ClassVoteUiEvent.NavigateToPerspective -> {
                    onNavigateToPerspective(event.battleId, event.classId)
                }

                ClassVoteUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))

                ClassVoteUiEvent.ShowActionFailedToast -> toastState.show(getString(Res.string.toast_action_failed))
            }
        }
    }

    ClassVoteContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun ClassVoteContent(
    uiState: ClassVoteUiState,
    onAction: (ClassVoteUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val classVote = uiState.classVote

    val deadlineText = rememberClassDeadlineText(classVote?.deadline)
    val deadlineUntilText = if (deadlineText.isNotEmpty()) {
        stringResource(Res.string.class_deadline_until, deadlineText)
    } else {
        null
    }
    val classInfo = classVote?.let {
        VoteClassInfoUiModel(
            className = it.className,
            deadlineText = deadlineUntilText,
            isAiBattle = it.isAiBattle
        )
    }
    val voteUiState = VoteUiState(
        voteType = VoteType.POST,
        isLoading = uiState.isLoading,
        isRequesting = uiState.isRequesting,
        battleDetail = classVote?.battleDetail,
        selectedOptionId = uiState.selectedOptionId
    )

    VoteContent(
        uiState = voteUiState,
        onAction = { action ->
            when (action) {
                VoteUiAction.BackClick -> onAction(ClassVoteUiAction.BackClick)

                is VoteUiAction.OptionSelect -> onAction(ClassVoteUiAction.OptionSelect(action.optionId))

                VoteUiAction.SubmitClick -> onAction(ClassVoteUiAction.SubmitClick)

                VoteUiAction.ShareClick,
                is VoteUiAction.ShareChannelClick,
                VoteUiAction.ShareDismiss,
                VoteUiAction.PointShortageConfirm,
                VoteUiAction.PointShortageDismiss,
                is VoteUiAction.InstagramCaptureReceive -> Unit
            }
        },
        modifier = modifier,
        classInfo = classInfo
    )
}

@Preview(showBackground = true)
@Composable
private fun ClassVoteContentPreview() {
    PickeTheme {
        ClassVoteContent(
            uiState = ClassVoteUiState(
                isLoading = false,
                classVote = ClassVoteUiModel(
                    battleId = 1L,
                    className = "1학년 3반 사회 토론",
                    deadline = DummyData.dummyClassDeadline,
                    isAiBattle = false,
                    battleDetail = DummyData.dummyBattleDetail
                )
            ),
            onAction = {}
        )
    }
}

@Preview(name = "커스텀 배틀", showBackground = true)
@Composable
private fun ClassVoteContentAiBattlePreview() {
    PickeTheme {
        ClassVoteContent(
            uiState = ClassVoteUiState(
                isLoading = false,
                classVote = ClassVoteUiModel(
                    battleId = 1L,
                    className = "1학년 3반 사회 토론",
                    deadline = DummyData.dummyClassDeadline,
                    isAiBattle = true,
                    battleDetail = DummyData.dummyBattleDetail
                ),
                selectedOptionId = DummyData.dummyBattleDetail.options.first().optionId
            ),
            onAction = {}
        )
    }
}