package com.picke.presentation.ui.classroom.classdebate

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.ui.classroom.classdebate.component.ClassDebateRoundProgress
import com.picke.presentation.ui.classroom.classdebate.component.ClassRetryChip
import com.picke.presentation.ui.classroom.classdebate.model.ClassDebateMessageUiModel
import com.picke.presentation.ui.classroom.classdebate.model.ClassDebateSpeaker
import com.picke.presentation.ui.classroom.classdebate.model.ClassDebateStatus
import com.picke.presentation.ui.classroom.classdebate.model.ClassDebateUiAction
import com.picke.presentation.ui.classroom.classdebate.model.ClassDebateUiEvent
import com.picke.presentation.ui.classroom.classdebate.model.ClassDebateUiState
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.component.PickeChatBubble
import com.picke.presentation.ui.component.PickeChatSkeleton
import com.picke.presentation.ui.component.PickeCommentInput
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.component.ProfileImageKind
import com.picke.presentation.ui.component.dialog.PickeConfirmDialog
import com.picke.presentation.ui.component.dialog.PickeConfirmDialogStyle
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.presentation.util.appendHighlighted
import com.picke.presentation.util.hasFinalConsonant
import com.picke.resources.Res
import com.picke.resources.class_debate_ai_badge
import com.picke.resources.class_debate_failed
import com.picke.resources.class_debate_final_vote
import com.picke.resources.class_debate_final_vote_dialog_confirm
import com.picke.resources.class_debate_final_vote_dialog_message
import com.picke.resources.class_debate_generating
import com.picke.resources.class_debate_input_placeholder
import com.picke.resources.class_debate_intro_choice
import com.picke.resources.class_debate_intro_choice_format_eul
import com.picke.resources.class_debate_intro_choice_format_reul
import com.picke.resources.class_debate_intro_opponent
import com.picke.resources.class_debate_intro_start_format_gwa
import com.picke.resources.class_debate_intro_start_format_wa
import com.picke.resources.class_member_me
import com.picke.resources.illust_owl
import com.picke.resources.toast_action_failed
import com.picke.resources.toast_load_failed
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object ClassDebateScreenDimens {
    val chatTopPadding = 28.dp
    val speakerGroupSpacing = 14.dp
}

@Composable
fun ClassDebateScreen(
    onNavigateBack: () -> Unit,
    onNavigateToClassPostVote: (classId: Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ClassDebateViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                ClassDebateUiEvent.NavigateBack -> onNavigateBack()

                is ClassDebateUiEvent.NavigateToClassPostVote -> onNavigateToClassPostVote(event.classId)

                ClassDebateUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))

                ClassDebateUiEvent.ShowActionFailedToast -> toastState.show(getString(Res.string.toast_action_failed))
            }
        }
    }

    ClassDebateContent(
        uiState = uiState,
        inputFieldState = viewModel.inputFieldState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun ClassDebateContent(
    uiState: ClassDebateUiState,
    inputFieldState: TextFieldState,
    onAction: (ClassDebateUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val debate = uiState.debate
    val replyContent = inputFieldState.text.toString().trim()
    val replyMinLength = debate?.replyMinLength
    val inputHint = if (replyMinLength != null) {
        stringResource(Res.string.class_debate_input_placeholder, replyMinLength)
    } else {
        ""
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column(
                modifier = Modifier.statusBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6)
            ) {
                PickeTopAppBar(
                    backgroundColor = PickeTheme.colors.backgroundBeige,
                    title = PickeTopAppBarTitle.Start(uiState.battleTitle),
                    onBackClick = { onAction(ClassDebateUiAction.BackClick) },
                    titleColor = PickeTheme.colors.textSubtler
                )

                ClassDebateRoundProgress(
                    currentRound = uiState.displayRound,
                    totalRounds = ClassDebateUiState.TOTAL_ROUNDS,
                    modifier = Modifier.padding(horizontal = SpacingTokens.s16)
                )
            }
        },
        bottomBar = {
            if (uiState.isFinished) {
                PickeButton(
                    text = stringResource(Res.string.class_debate_final_vote),
                    onClick = { onAction(ClassDebateUiAction.FinalVoteClick) },
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(SpacingTokens.s16)
                )
            } else {
                PickeCommentInput(
                    textFieldState = inputFieldState,
                    hintText = inputHint,
                    onSubmit = { onAction(ClassDebateUiAction.SendClick(replyContent)) },
                    enabled = uiState.isReplyEnabled,
                    isSubmitEnabled = uiState.isReplySendable(replyContent),
                    maxLength = debate?.replyMaxLength,
                    errorText = uiState.replyRejectionMessage
                )
            }
        },
        containerColor = PickeTheme.colors.backgroundBeige,
        contentWindowInsets = WindowInsets(0.dp)
    ) { innerPadding ->
        when {
            uiState.isLoading -> PickeChatSkeleton(modifier = Modifier.padding(innerPadding))

            debate != null -> {
                ClassDebateChatSection(
                    myChoice = debate.myChoice,
                    opponentName = debate.opponentName,
                    opponentImageUrl = debate.opponentImageUrl,
                    messages = debate.messages,
                    isOpponentGenerating = uiState.isOpponentGenerating,
                    isOpponentFailed = uiState.isOpponentFailed,
                    isRetryVisible = uiState.isRetryVisible,
                    onRetryClick = { onAction(ClassDebateUiAction.RetryClick) },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            else -> {
                PickeLoadFailedSection(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxWidth()
                        .padding(SpacingTokens.s16)
                )
            }
        }
    }

    if (uiState.isFinalVoteDialogVisible) {
        PickeConfirmDialog(
            message = stringResource(Res.string.class_debate_final_vote_dialog_message),
            onConfirm = { onAction(ClassDebateUiAction.FinalVoteDialogDismiss) },
            onDismiss = { onAction(ClassDebateUiAction.FinalVoteConfirm) },
            confirmText = stringResource(Res.string.class_debate_final_vote_dialog_confirm),
            dismissText = stringResource(Res.string.class_debate_final_vote),
            style = PickeConfirmDialogStyle.HEADING,
            onDismissRequest = { onAction(ClassDebateUiAction.FinalVoteDialogDismiss) }
        )
    }
}

@Composable
private fun ClassDebateChatSection(
    myChoice: String,
    opponentName: String,
    opponentImageUrl: String?,
    messages: List<ClassDebateMessageUiModel>,
    isOpponentGenerating: Boolean,
    isOpponentFailed: Boolean,
    isRetryVisible: Boolean,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val myLabel = stringResource(Res.string.class_member_me)
    val aiBadge = stringResource(Res.string.class_debate_ai_badge)
    val pendingText = if (isOpponentGenerating) {
        stringResource(Res.string.class_debate_generating)
    } else {
        stringResource(Res.string.class_debate_failed)
    }

    val listState = rememberLazyListState()

    val isPendingVisible = isOpponentGenerating || isOpponentFailed
    val isPendingNewSpeaker = messages.lastOrNull()?.speaker != ClassDebateSpeaker.AI
    val pendingItemCount = if (isPendingVisible) 1 else 0
    val retryItemCount = if (isRetryVisible) 1 else 0
    val lastItemIndex = messages.size + pendingItemCount + retryItemCount

    LaunchedEffect(lastItemIndex) {
        if (lastItemIndex > 0) listState.animateScrollToItem(lastItemIndex)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(
            start = SpacingTokens.s16,
            top = ClassDebateScreenDimens.chatTopPadding,
            end = SpacingTokens.s16,
            bottom = SpacingTokens.s8
        ),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6)
    ) {
        item {
            ClassDebateIntroSection(myChoice = myChoice, opponentName = opponentName)
        }

        itemsIndexed(
            items = messages,
            key = { _, message -> message.messageId }
        ) { index, message ->
            val isOpponent = message.speaker == ClassDebateSpeaker.AI
            val isNewSpeaker = index == 0 || messages[index - 1].speaker != message.speaker
            val avatarKind = if (isOpponent) {
                ProfileImageKind.PHILOSOPHER
            } else {
                ProfileImageKind.CHARACTER
            }
            val groupTopPadding = if (isNewSpeaker) {
                ClassDebateScreenDimens.speakerGroupSpacing
            } else {
                SpacingTokens.s0
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = groupTopPadding),
                verticalArrangement = Arrangement.spacedBy(SpacingTokens.s6)
            ) {
                message.bubbles.forEachIndexed { bubbleIndex, bubble ->
                    PickeChatBubble(
                        text = bubble,
                        speakerName = if (isOpponent) opponentName else myLabel,
                        avatarUrl = if (isOpponent) opponentImageUrl else null,
                        isLeft = isOpponent,
                        showAvatarAndName = isNewSpeaker && bubbleIndex == 0,
                        avatarKind = avatarKind,
                        defaultAvatarRes = if (isOpponent) null else Res.drawable.illust_owl,
                        nameBadge = if (isOpponent) aiBadge else null
                    )
                }
            }
        }

        if (isPendingVisible) {
            item {
                val pendingTopPadding = if (isPendingNewSpeaker) {
                    ClassDebateScreenDimens.speakerGroupSpacing
                } else {
                    SpacingTokens.s0
                }

                PickeChatBubble(
                    text = pendingText,
                    speakerName = opponentName,
                    avatarUrl = opponentImageUrl,
                    isLeft = true,
                    showAvatarAndName = isPendingNewSpeaker,
                    modifier = Modifier.padding(top = pendingTopPadding),
                    isDimmed = isOpponentGenerating,
                    nameBadge = aiBadge
                )
            }
        }

        if (isRetryVisible) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    ClassRetryChip(onClick = onRetryClick)
                }
            }
        }
    }
}

@Composable
private fun ClassDebateIntroSection(
    myChoice: String,
    opponentName: String,
    modifier: Modifier = Modifier
) {
    val choiceText = stringResource(Res.string.class_debate_intro_choice, myChoice)
    val opponentText = stringResource(Res.string.class_debate_intro_opponent, opponentName)
    val choiceLine = if (myChoice.hasFinalConsonant()) {
        stringResource(Res.string.class_debate_intro_choice_format_eul, choiceText)
    } else {
        stringResource(Res.string.class_debate_intro_choice_format_reul, choiceText)
    }
    val startLineRes = if (opponentName.hasFinalConsonant()) {
        Res.string.class_debate_intro_start_format_gwa
    } else {
        Res.string.class_debate_intro_start_format_wa
    }
    val startLine = stringResource(startLineRes, opponentText, ClassDebateUiState.TOTAL_ROUNDS)

    val highlightStyle =
        SpanStyle(color = PickeTheme.colors.textDefault, fontWeight = FontWeight.Bold)
    val introText = remember(choiceLine, startLine, highlightStyle) {
        buildAnnotatedString {
            appendHighlighted(text = choiceLine, highlight = choiceText, style = highlightStyle)
            append("\n")
            appendHighlighted(text = startLine, highlight = opponentText, style = highlightStyle)
        }
    }

    Text(
        text = introText,
        modifier = modifier
            .fillMaxWidth()
            .background(PickeTheme.colors.beige500, RoundedCornerShape(RadiusTokens.default))
            .padding(vertical = SpacingTokens.s12),
        color = PickeTheme.colors.textDefault,
        textAlign = TextAlign.Center,
        style = PickeTheme.typography.captionMdMedium
    )
}

@Preview(name = "진행 중", showBackground = true)
@Composable
private fun ClassDebateContentPreview() {
    val debate = DummyData.dummyClassDebate
    val messages =
        debate.messages + DummyData.dummyClassDebateMyMessage + DummyData.dummyClassDebateReply

    PickeTheme {
        ClassDebateContent(
            uiState = ClassDebateUiState(
                isLoading = false,
                battleTitle = DummyData.dummyClassDebateTitle,
                debate = debate.copy(round = 2, messages = messages)
            ),
            inputFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}

@Preview(name = "반박 반려", showBackground = true)
@Composable
private fun ClassDebateReplyRejectedPreview() {
    PickeTheme {
        ClassDebateContent(
            uiState = ClassDebateUiState(
                isLoading = false,
                battleTitle = DummyData.dummyClassDebateTitle,
                debate = DummyData.dummyClassDebate,
                replyRejectionMessage = "내용을 알 수 있는 문장으로 생각을 적어 주세요."
            ),
            inputFieldState = rememberTextFieldState(initialText = "ㅋㅋㅋㅋㅋㅋㅋㅋㅋㅋㅋㅋㅋㅋㅋㅋㅋㅋㅋㅋ"),
            onAction = {}
        )
    }
}

@Preview(name = "AI 주장 생성 중", showBackground = true)
@Composable
private fun ClassDebateGeneratingPreview() {
    val debate = DummyData.dummyClassDebate
    val messages = debate.messages + DummyData.dummyClassDebateMyMessage

    PickeTheme {
        ClassDebateContent(
            uiState = ClassDebateUiState(
                isLoading = false,
                battleTitle = DummyData.dummyClassDebateTitle,
                debate = debate.copy(
                    round = 2,
                    status = ClassDebateStatus.GENERATING,
                    canReply = false,
                    messages = messages
                )
            ),
            inputFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}

@Preview(name = "AI 주장 생성 실패", showBackground = true)
@Composable
private fun ClassDebateFailedPreview() {
    val debate = DummyData.dummyClassDebate
    val messages = debate.messages + DummyData.dummyClassDebateMyMessage

    PickeTheme {
        ClassDebateContent(
            uiState = ClassDebateUiState(
                isLoading = false,
                battleTitle = DummyData.dummyClassDebateTitle,
                debate = debate.copy(
                    round = 2,
                    status = ClassDebateStatus.FAILED,
                    canReply = false,
                    canRetry = true,
                    messages = messages
                )
            ),
            inputFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}

@Preview(name = "토론 종료", showBackground = true)
@Composable
private fun ClassDebateFinishedPreview() {
    val debate = DummyData.dummyClassDebate
    val messages = debate.messages + DummyData.dummyClassDebateMyMessage

    PickeTheme {
        ClassDebateContent(
            uiState = ClassDebateUiState(
                isLoading = false,
                battleTitle = DummyData.dummyClassDebateTitle,
                debate = debate.copy(
                    round = ClassDebateUiState.TOTAL_ROUNDS,
                    status = ClassDebateStatus.COMPLETED,
                    canReply = false,
                    messages = messages
                )
            ),
            inputFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}

@Preview(name = "최종 투표 다이얼로그", showBackground = true)
@Composable
private fun ClassDebateFinalVoteDialogPreview() {
    val debate = DummyData.dummyClassDebate
    val messages = debate.messages + DummyData.dummyClassDebateMyMessage

    PickeTheme {
        ClassDebateContent(
            uiState = ClassDebateUiState(
                isLoading = false,
                battleTitle = DummyData.dummyClassDebateTitle,
                debate = debate.copy(
                    round = ClassDebateUiState.TOTAL_ROUNDS,
                    status = ClassDebateStatus.COMPLETED,
                    canReply = false,
                    messages = messages
                ),
                isFinalVoteDialogVisible = true
            ),
            inputFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}