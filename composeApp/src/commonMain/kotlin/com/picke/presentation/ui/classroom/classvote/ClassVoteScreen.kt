package com.picke.presentation.ui.classroom.classvote

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteType
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteUiAction
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteUiEvent
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteUiModel
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteUiState
import com.picke.presentation.ui.classroom.component.rememberClassDeadlineText
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.vote.VoteContent
import com.picke.presentation.ui.vote.model.VoteClassInfoUiModel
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
import org.koin.core.parameter.parametersOf

@Composable
fun ClassVoteScreen(
    classVoteType: ClassVoteType,
    onNavigateBack: () -> Unit,
    onNavigateToScenario: (battleId: Long, classId: Long) -> Unit,
    onNavigateToClassDebate: (Long) -> Unit,
    onNavigateToPerspective: (battleId: Long, classId: Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ClassVoteViewModel = koinViewModel(parameters = { parametersOf(classVoteType) })
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                ClassVoteUiEvent.NavigateBack -> onNavigateBack()

                is ClassVoteUiEvent.NavigateToScenario -> {
                    onNavigateToScenario(event.battleId, event.classId)
                }

                is ClassVoteUiEvent.NavigateToClassDebate -> onNavigateToClassDebate(event.classId)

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

    val isResultView = uiState.classVoteType == ClassVoteType.RESULT
    val classInfo = classVote?.let {
        VoteClassInfoUiModel(
            className = it.className,
            deadlineText = deadlineUntilText,
            isAiBattle = it.isAiBattle,
            isResultView = isResultView
        )
    }
    val voteUiState = VoteUiState(
        voteType = uiState.classVoteType.voteType,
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

                VoteUiAction.SubmitClick -> {
                    val submitAction = if (isResultView) {
                        ClassVoteUiAction.ResultClick
                    } else {
                        ClassVoteUiAction.SubmitClick
                    }
                    onAction(submitAction)
                }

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

@Preview(name = "사전 투표", showBackground = true)
@Composable
private fun ClassVoteContentPreVotePreview() {
    PickeTheme {
        ClassVoteContent(
            uiState = ClassVoteUiState(
                classVoteType = ClassVoteType.PRE,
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

@Preview(name = "최종 투표", showBackground = true)
@Composable
private fun ClassVoteContentPreview() {
    PickeTheme {
        ClassVoteContent(
            uiState = ClassVoteUiState(
                classVoteType = ClassVoteType.POST,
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

@Preview(name = "최종 투표 커스텀 배틀", showBackground = true)
@Composable
private fun ClassVoteContentAiBattlePreview() {
    PickeTheme {
        ClassVoteContent(
            uiState = ClassVoteUiState(
                classVoteType = ClassVoteType.POST,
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

@Preview(name = "결과 보기", showBackground = true)
@Composable
private fun ClassVoteContentResultPreview() {
    PickeTheme {
        ClassVoteContent(
            uiState = ClassVoteUiState(
                classVoteType = ClassVoteType.RESULT,
                isLoading = false,
                classVote = ClassVoteUiModel(
                    battleId = 1L,
                    className = "1학년 3반 사회 토론",
                    deadline = DummyData.dummyClassDeadline,
                    isAiBattle = true,
                    battleDetail = DummyData.dummyBattleDetail
                )
            ),
            onAction = {}
        )
    }
}