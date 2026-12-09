package com.picke.presentation.ui.classroom.classmember

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.ui.classroom.classmember.component.ClassMemberItem
import com.picke.presentation.ui.classroom.classmember.component.ClassMemberSkeleton
import com.picke.presentation.ui.classroom.classmember.component.ClassNameSheet
import com.picke.presentation.ui.classroom.classmember.model.ClassMemberUiAction
import com.picke.presentation.ui.classroom.classmember.model.ClassMemberUiEvent
import com.picke.presentation.ui.classroom.classmember.model.ClassMemberUiState
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickeTextField
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.component.dialog.PickeConfirmDialog
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.class_detail_member
import com.picke.resources.class_join_name_duplicated
import com.picke.resources.class_member_count
import com.picke.resources.class_member_remove
import com.picke.resources.class_member_remove_confirm
import com.picke.resources.class_member_search_placeholder
import com.picke.resources.ic_search
import com.picke.resources.toast_action_failed
import com.picke.resources.toast_load_failed
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private const val CLASS_MEMBER_SKELETON_COUNT = 6

@Composable
fun ClassMemberScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ClassMemberViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                ClassMemberUiEvent.NavigateBack -> onNavigateBack()

                ClassMemberUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))

                ClassMemberUiEvent.ShowNameDuplicatedToast -> toastState.show(getString(Res.string.class_join_name_duplicated))

                ClassMemberUiEvent.ShowActionFailedToast -> toastState.show(getString(Res.string.toast_action_failed))
            }
        }
    }

    ClassMemberContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun ClassMemberContent(
    uiState: ClassMemberUiState,
    onAction: (ClassMemberUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    val filteredMembers = uiState.filteredMembers

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        PickeTopAppBar(
            backgroundColor = backgroundColor,
            title = PickeTopAppBarTitle.Center(stringResource(Res.string.class_detail_member)),
            onBackClick = { onAction(ClassMemberUiAction.BackClick) },
            titleColor = PickeTheme.colors.textSubtler
        )

        PickeTextField(
            value = uiState.query,
            onValueChange = { query -> onAction(ClassMemberUiAction.QueryChange(query)) },
            minHeight = ComponentNumberTokens.inputTextfieldHeight,
            textStyle = PickeTheme.typography.bodyXsMedium,
            modifier = Modifier.padding(
                start = SpacingTokens.s16,
                top = SpacingTokens.s16,
                end = SpacingTokens.s16
            ),
            placeholder = stringResource(Res.string.class_member_search_placeholder),
            leadingIcon = Res.drawable.ic_search,
            contentPadding = PaddingValues(
                horizontal = SpacingTokens.s12,
                vertical = SpacingTokens.s8
            )
        )

        Text(
            text = stringResource(
                Res.string.class_member_count,
                uiState.participantCount,
                uiState.capacity
            ),
            modifier = Modifier.padding(
                start = SpacingTokens.s16,
                top = SpacingTokens.s20,
                end = SpacingTokens.s16,
                bottom = SpacingTokens.s4
            ),
            color = PickeTheme.colors.textMuted,
            style = PickeTheme.typography.bodySmMedium
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = SpacingTokens.s16,
                end = SpacingTokens.s16,
                bottom = SpacingTokens.s24
            )
        ) {
            when {
                uiState.isLoading -> {
                    items(count = CLASS_MEMBER_SKELETON_COUNT) {
                        ClassMemberSkeleton()
                    }
                }

                filteredMembers != null -> {
                    items(items = filteredMembers, key = { it.memberId }) { member ->
                        ClassMemberItem(
                            member = member,
                            canRemove = uiState.isOperatorViewer && !member.isMe,
                            onEditNameClick = { onAction(ClassMemberUiAction.EditNameClick) },
                            onRemoveClick = { onAction(ClassMemberUiAction.RemoveClick(member)) }
                        )

                        HorizontalDivider(
                            thickness = ComponentNumberTokens.borderWidthRegular,
                            color = PickeTheme.colors.colorBorderBeige
                        )
                    }
                }

                else -> {
                    item {
                        PickeLoadFailedSection(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = SpacingTokens.s12)
                        )
                    }
                }
            }
        }
    }

    if (uiState.isNameSheetVisible) {
        ClassNameSheet(
            isConfirmEnabled = uiState.isNameConfirmEnabled,
            name = uiState.editingName,
            onNameChange = { name -> onAction(ClassMemberUiAction.EditingNameChange(name)) },
            onConfirm = { onAction(ClassMemberUiAction.NameConfirm) },
            onDismiss = { onAction(ClassMemberUiAction.NameSheetDismiss) }
        )
    }

    if (uiState.removingMember != null) {
        PickeConfirmDialog(
            message = stringResource(
                Res.string.class_member_remove_confirm,
                uiState.removingMember.name
            ),
            onConfirm = { onAction(ClassMemberUiAction.RemoveConfirm) },
            onDismiss = { onAction(ClassMemberUiAction.RemoveDialogDismiss) },
            confirmText = stringResource(Res.string.class_member_remove)
        )
    }
}

@Preview(name = "멤버 목록", showBackground = true)
@Composable
private fun ClassMemberContentPreview() {
    PickeTheme {
        ClassMemberContent(
            uiState = ClassMemberUiState(
                isLoading = false,
                capacity = 30,
                members = DummyData.dummyClassMembers
            ),
            onAction = {}
        )
    }
}

@Preview(name = "로딩", showBackground = true)
@Composable
private fun ClassMemberContentLoadingPreview() {
    PickeTheme {
        ClassMemberContent(
            uiState = ClassMemberUiState(),
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패", showBackground = true)
@Composable
private fun ClassMemberContentLoadFailedPreview() {
    PickeTheme {
        ClassMemberContent(
            uiState = ClassMemberUiState(isLoading = false),
            onAction = {}
        )
    }
}