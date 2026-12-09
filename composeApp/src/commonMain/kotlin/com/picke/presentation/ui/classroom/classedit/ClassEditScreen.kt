package com.picke.presentation.ui.classroom.classedit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.ui.classroom.classedit.component.ClassEditSkeleton
import com.picke.presentation.ui.classroom.classedit.model.ClassEditUiAction
import com.picke.presentation.ui.classroom.classedit.model.ClassEditUiEvent
import com.picke.presentation.ui.classroom.classedit.model.ClassEditUiState
import com.picke.presentation.ui.classroom.component.ClassBattleCard
import com.picke.presentation.ui.classroom.component.ClassDeadlineField
import com.picke.presentation.ui.classroom.component.ClassSettingErrorText
import com.picke.presentation.ui.classroom.component.ClassTitledBlock
import com.picke.presentation.ui.classroom.component.deadline.ClassDeadlineSheet
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickeTextField
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.class_edit_closed_toast
import com.picke.resources.class_edit_deadline_range_error
import com.picke.resources.class_edit_headline
import com.picke.resources.class_edit_save
import com.picke.resources.class_edit_title
import com.picke.resources.class_setting_deadline_label
import com.picke.resources.class_setting_name_blank_error
import com.picke.resources.class_setting_name_label
import com.picke.resources.class_setting_name_placeholder
import com.picke.resources.class_setting_selected_battle
import com.picke.resources.toast_action_failed
import com.picke.resources.toast_load_failed
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object ClassEditScreenDimens {
    val blockSpacing = 7.dp
}

@Composable
fun ClassEditScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ClassEditViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                ClassEditUiEvent.NavigateBack -> onNavigateBack()

                ClassEditUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))

                ClassEditUiEvent.ShowActionFailedToast -> toastState.show(getString(Res.string.toast_action_failed))

                ClassEditUiEvent.ShowClassClosedToast -> toastState.show(getString(Res.string.class_edit_closed_toast))
            }
        }
    }

    ClassEditContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun ClassEditContent(
    uiState: ClassEditUiState,
    onAction: (ClassEditUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    val deadline = uiState.deadline

    Scaffold(
        modifier = modifier
            .background(backgroundColor)
            .systemBarsPadding(),
        topBar = {
            PickeTopAppBar(
                backgroundColor = backgroundColor,
                title = PickeTopAppBarTitle.Center(stringResource(Res.string.class_edit_title)),
                onBackClick = { onAction(ClassEditUiAction.BackClick) },
                titleColor = PickeTheme.colors.textSubtler
            )
        },
        bottomBar = {
            PickeButton(
                text = stringResource(Res.string.class_edit_save),
                onClick = { onAction(ClassEditUiAction.SaveClick) },
                modifier = Modifier.padding(
                    start = SpacingTokens.s16,
                    end = SpacingTokens.s16,
                    bottom = SpacingTokens.s16
                ),
                enabled = uiState.isSaveEnabled
            )
        },
        containerColor = backgroundColor,
        contentWindowInsets = WindowInsets(0.dp)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(SpacingTokens.s16)
        ) {
            Text(
                text = stringResource(Res.string.class_edit_headline),
                color = PickeTheme.colors.textDefault,
                style = PickeTheme.typography.headingXl
            )

            Spacer(modifier = Modifier.height(SpacingTokens.s32))
            when {
                uiState.isLoading -> ClassEditSkeleton()

                uiState.originalClassName != null -> {
                    ClassEditFormSection(
                        uiState = uiState,
                        onClassNameChange = { name ->
                            onAction(ClassEditUiAction.ClassNameChange(name))
                        },
                        onDeadlineClick = { onAction(ClassEditUiAction.DeadlineFieldClick) }
                    )
                }

                else -> PickeLoadFailedSection(modifier = Modifier.fillMaxWidth())
            }
        }
    }

    if (uiState.isDeadlineSheetVisible && deadline != null) {
        ClassDeadlineSheet(
            deadline = deadline,
            onConfirm = { selected -> onAction(ClassEditUiAction.DeadlineConfirm(selected)) },
            onDismiss = { onAction(ClassEditUiAction.DeadlineSheetDismiss) }
        )
    }
}

@Composable
private fun ClassEditFormSection(
    uiState: ClassEditUiState,
    onClassNameChange: (String) -> Unit,
    onDeadlineClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(ClassEditScreenDimens.blockSpacing)
    ) {
        ClassTitledBlock(
            title = stringResource(Res.string.class_setting_name_label),
            isRequired = true,
            contentSpacing = SpacingTokens.s8
        ) {
            Column {
                PickeTextField(
                    value = uiState.className,
                    onValueChange = onClassNameChange,
                    minHeight = ComponentNumberTokens.inputTextfieldHeight,
                    textStyle = PickeTheme.typography.bodyXsMedium,
                    placeholder = stringResource(Res.string.class_setting_name_placeholder),
                    isError = uiState.isClassNameInvalid
                )

                ClassSettingErrorText(
                    text = stringResource(Res.string.class_setting_name_blank_error),
                    isVisible = uiState.isClassNameInvalid
                )
            }
        }

        ClassTitledBlock(
            title = stringResource(Res.string.class_setting_deadline_label),
            contentSpacing = SpacingTokens.s8
        ) {
            Column {
                ClassDeadlineField(
                    deadline = uiState.deadline,
                    isEnabled = true,
                    onClick = onDeadlineClick,
                    isError = uiState.isDeadlineOutOfRange
                )

                ClassSettingErrorText(
                    text = stringResource(Res.string.class_edit_deadline_range_error),
                    isVisible = uiState.isDeadlineOutOfRange
                )
            }
        }

        uiState.battle?.let { battle ->
            ClassTitledBlock(title = stringResource(Res.string.class_setting_selected_battle)) {
                ClassBattleCard(battle = battle)
            }
        }
    }
}

@Preview(name = "수정 전", showBackground = true)
@Composable
private fun ClassEditContentPreview() {
    val deadline = LocalDateTime(year = 2026, month = 12, day = 31, hour = 14, minute = 0)

    PickeTheme {
        ClassEditContent(
            uiState = ClassEditUiState(
                isLoading = false,
                originalClassName = "3학년 2반 철학 토론",
                className = "3학년 2반 철학 토론",
                originalDeadline = deadline,
                deadline = deadline,
                ticketEndDate = LocalDate(year = 2027, month = 4, day = 1),
                battle = DummyData.dummyClassBattles.first()
            ),
            onAction = {}
        )
    }
}

@Preview(name = "입력 오류", showBackground = true)
@Composable
private fun ClassEditContentErrorPreview() {
    val originalDeadline = LocalDateTime(year = 2026, month = 12, day = 31, hour = 14, minute = 0)

    PickeTheme {
        ClassEditContent(
            uiState = ClassEditUiState(
                isLoading = false,
                originalClassName = "3학년 2반 철학 토론",
                className = " ",
                isClassNameInvalid = true,
                originalDeadline = originalDeadline,
                deadline = LocalDateTime(year = 2026, month = 12, day = 30, hour = 14, minute = 0),
                isDeadlineOutOfRange = true
            ),
            onAction = {}
        )
    }
}