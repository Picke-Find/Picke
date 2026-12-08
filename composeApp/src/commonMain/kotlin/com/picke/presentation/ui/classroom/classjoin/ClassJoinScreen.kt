package com.picke.presentation.ui.classroom.classjoin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.picke.presentation.ui.classroom.classjoin.model.ClassJoinDialog
import com.picke.presentation.ui.classroom.classjoin.model.ClassJoinStep
import com.picke.presentation.ui.classroom.classjoin.model.ClassJoinUiAction
import com.picke.presentation.ui.classroom.classjoin.model.ClassJoinUiEvent
import com.picke.presentation.ui.classroom.classjoin.model.ClassJoinUiState
import com.picke.presentation.ui.classroom.classjoin.step.ClassJoinCodeStep
import com.picke.presentation.ui.classroom.classjoin.step.ClassJoinNameStep
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.component.PickeHeadline
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.component.dialog.PickeSingleActionDialog
import com.picke.presentation.ui.component.dialog.PickeSingleActionDialogStyle
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.class_join_action
import com.picke.resources.class_join_description
import com.picke.resources.class_join_dialog_already_joined
import com.picke.resources.class_join_dialog_class_closed
import com.picke.resources.class_join_dialog_class_deleted
import com.picke.resources.class_join_dialog_class_full
import com.picke.resources.class_join_dialog_invalid_code
import com.picke.resources.class_join_dialog_member_removed
import com.picke.resources.class_join_dialog_ticket_ended
import com.picke.resources.class_join_headline
import com.picke.resources.class_join_title
import com.picke.resources.class_name_sheet_description
import com.picke.resources.class_name_sheet_enter
import com.picke.resources.class_name_sheet_title
import com.picke.resources.dialog_ok
import com.picke.resources.toast_action_failed
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object ClassJoinScreenDimens {
    val bottomButtonTopPadding = 10.dp
}

@Composable
fun ClassJoinScreen(
    onNavigateBack: () -> Unit,
    onNavigateToClassDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ClassJoinViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    val navigationEventState = rememberNavigationEventState(NavigationEventInfo.None)

    NavigationBackHandler(
        state = navigationEventState,
        onBackCompleted = { viewModel.onAction(ClassJoinUiAction.BackClick) }
    )

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                ClassJoinUiEvent.NavigateBack -> onNavigateBack()

                is ClassJoinUiEvent.NavigateToClassDetail -> onNavigateToClassDetail(event.classId)

                ClassJoinUiEvent.ShowActionFailedToast -> toastState.show(getString(Res.string.toast_action_failed))
            }
        }
    }

    ClassJoinContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun ClassJoinContent(
    uiState: ClassJoinUiState,
    onAction: (ClassJoinUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    val nextButtonRes = when (uiState.step) {
        ClassJoinStep.CODE -> Res.string.class_join_action
        ClassJoinStep.NAME -> Res.string.class_name_sheet_enter
    }

    Scaffold(
        modifier = modifier
            .background(backgroundColor)
            .systemBarsPadding()
            .imePadding(),
        topBar = {
            PickeTopAppBar(
                backgroundColor = backgroundColor,
                title = PickeTopAppBarTitle.Center(stringResource(Res.string.class_join_title)),
                onBackClick = { onAction(ClassJoinUiAction.BackClick) },
                titleColor = PickeTheme.colors.textSubtler
            )
        },
        bottomBar = {
            ClassJoinBottomSection(
                buttonText = stringResource(nextButtonRes),
                isButtonEnabled = uiState.isNextEnabled,
                onButtonClick = { onAction(ClassJoinUiAction.NextClick) }
            )
        },
        containerColor = backgroundColor,
        contentWindowInsets = WindowInsets(0.dp)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(SpacingTokens.s16),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s20)
        ) {
            when (uiState.step) {
                ClassJoinStep.CODE -> {
                    PickeHeadline(
                        title = stringResource(Res.string.class_join_headline),
                        description = stringResource(
                            Res.string.class_join_description,
                            ClassJoinUiState.CODE_LENGTH
                        )
                    )

                    ClassJoinCodeStep(
                        code = uiState.code,
                        onCodeChange = { code -> onAction(ClassJoinUiAction.CodeChange(code)) },
                        isCodeInvalid = uiState.isCodeInvalid
                    )
                }

                ClassJoinStep.NAME -> {
                    PickeHeadline(
                        title = stringResource(Res.string.class_name_sheet_title),
                        description = stringResource(Res.string.class_name_sheet_description)
                    )

                    ClassJoinNameStep(
                        name = uiState.name,
                        onNameChange = { name -> onAction(ClassJoinUiAction.NameChange(name)) },
                        isNameDuplicated = uiState.isNameDuplicated
                    )
                }
            }
        }
    }

    uiState.dialog?.let { dialog ->
        PickeSingleActionDialog(
            message = stringResource(dialog.messageRes()),
            buttonText = stringResource(Res.string.dialog_ok),
            onConfirm = { onAction(ClassJoinUiAction.DialogDismiss) },
            onDismiss = { onAction(ClassJoinUiAction.DialogDismiss) },
            style = PickeSingleActionDialogStyle.BODY
        )
    }
}

@Composable
private fun ClassJoinBottomSection(
    buttonText: String,
    isButtonEnabled: Boolean,
    onButtonClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = SpacingTokens.s16,
                top = ClassJoinScreenDimens.bottomButtonTopPadding,
                end = SpacingTokens.s16,
                bottom = SpacingTokens.s16
            )
    ) {
        PickeButton(
            text = buttonText,
            onClick = onButtonClick,
            enabled = isButtonEnabled
        )
    }
}

private fun ClassJoinDialog.messageRes(): StringResource = when (this) {
    ClassJoinDialog.INVALID_CODE -> Res.string.class_join_dialog_invalid_code
    ClassJoinDialog.MEMBER_REMOVED -> Res.string.class_join_dialog_member_removed
    ClassJoinDialog.CLASS_FULL -> Res.string.class_join_dialog_class_full
    ClassJoinDialog.CLASS_CLOSED -> Res.string.class_join_dialog_class_closed
    ClassJoinDialog.TICKET_ENDED -> Res.string.class_join_dialog_ticket_ended
    ClassJoinDialog.CLASS_DELETED -> Res.string.class_join_dialog_class_deleted
    ClassJoinDialog.ALREADY_JOINED -> Res.string.class_join_dialog_already_joined
}

@Preview(name = "코드 입력", showBackground = true)
@Composable
private fun ClassJoinContentCodePreview() {
    PickeTheme {
        ClassJoinContent(
            uiState = ClassJoinUiState(code = DummyData.dummyClassCode),
            onAction = {}
        )
    }
}

@Preview(name = "이름 입력", showBackground = true)
@Composable
private fun ClassJoinContentNamePreview() {
    PickeTheme {
        ClassJoinContent(
            uiState = ClassJoinUiState(
                step = ClassJoinStep.NAME,
                code = DummyData.dummyClassCode
            ),
            onAction = {}
        )
    }
}

@Preview(name = "이름 중복", showBackground = true)
@Composable
private fun ClassJoinContentNameDuplicatedPreview() {
    PickeTheme {
        ClassJoinContent(
            uiState = ClassJoinUiState(
                step = ClassJoinStep.NAME,
                code = DummyData.dummyClassCode,
                name = "권동현",
                isNameDuplicated = true
            ),
            onAction = {}
        )
    }
}

@Preview(name = "없는 코드", showBackground = true)
@Composable
private fun ClassJoinContentInvalidCodePreview() {
    PickeTheme {
        ClassJoinContent(
            uiState = ClassJoinUiState(
                code = DummyData.dummyClassCode,
                isCodeInvalid = true,
                dialog = ClassJoinDialog.INVALID_CODE
            ),
            onAction = {}
        )
    }
}