package com.picke.presentation.ui.classroom.classdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.ui.classroom.classdetail.component.ClassDetailBattleCard
import com.picke.presentation.ui.classroom.classdetail.component.ClassDetailInfoRow
import com.picke.presentation.ui.classroom.classdetail.component.ClassDetailSkeleton
import com.picke.presentation.ui.classroom.classdetail.model.ClassDetailInfoUiModel
import com.picke.presentation.ui.classroom.classdetail.model.ClassDetailUiAction
import com.picke.presentation.ui.classroom.classdetail.model.ClassDetailUiEvent
import com.picke.presentation.ui.classroom.classdetail.model.ClassDetailUiState
import com.picke.presentation.ui.classroom.component.ClassManageSheet
import com.picke.presentation.ui.classroom.component.rememberClassDeadlineText
import com.picke.presentation.ui.classroom.model.ClassBattleUiModel
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeBadge
import com.picke.presentation.ui.component.PickeBadgeColor
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarAction
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.component.dialog.PickeConfirmDialog
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.class_deadline_until
import com.picke.resources.class_delete
import com.picke.resources.class_delete_confirm
import com.picke.resources.class_detail_deadline_passed
import com.picke.resources.class_detail_edit
import com.picke.resources.class_detail_join_battle
import com.picke.resources.class_detail_member
import com.picke.resources.class_detail_member_count
import com.picke.resources.class_detail_not_participating
import com.picke.resources.class_detail_this_battle
import com.picke.resources.class_detail_title
import com.picke.resources.class_detail_view_result
import com.picke.resources.class_edit_closed_toast
import com.picke.resources.class_leave
import com.picke.resources.class_leave_confirm
import com.picke.resources.class_setting_deadline_label
import com.picke.resources.ic_more
import com.picke.resources.more
import com.picke.resources.my_class_status_ended
import com.picke.resources.my_class_status_in_progress
import com.picke.resources.my_class_view
import com.picke.resources.toast_action_failed
import com.picke.resources.toast_load_failed
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ClassDetailScreen(
    onNavigateBack: () -> Unit,
    onNavigateToClassEdit: (Long) -> Unit,
    onNavigateToClassMember: (Long) -> Unit,
    onNavigateToClassPreVote: (Long) -> Unit,
    onNavigateToScenario: (battleId: Long, classId: Long) -> Unit,
    onNavigateToClassDebate: (Long) -> Unit,
    onNavigateToClassPostVote: (Long) -> Unit,
    onNavigateToClassVoteResult: (Long) -> Unit,
    onNavigateToClassPerspective: (battleId: Long, classId: Long) -> Unit,
    onNavigateToClassResult: (Long) -> Unit,
    onNavigateToClassShare: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ClassDetailViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                ClassDetailUiEvent.NavigateBack -> onNavigateBack()

                is ClassDetailUiEvent.NavigateToClassMember -> onNavigateToClassMember(event.classId)

                is ClassDetailUiEvent.NavigateToClassEdit -> onNavigateToClassEdit(event.classId)

                is ClassDetailUiEvent.NavigateToClassPreVote -> onNavigateToClassPreVote(event.classId)

                is ClassDetailUiEvent.NavigateToScenario -> {
                    onNavigateToScenario(event.battleId, event.classId)
                }

                is ClassDetailUiEvent.NavigateToClassDebate -> onNavigateToClassDebate(event.classId)

                is ClassDetailUiEvent.NavigateToClassPostVote -> onNavigateToClassPostVote(event.classId)

                is ClassDetailUiEvent.NavigateToClassVoteResult -> onNavigateToClassVoteResult(event.classId)

                is ClassDetailUiEvent.NavigateToClassPerspective -> {
                    onNavigateToClassPerspective(event.battleId, event.classId)
                }

                is ClassDetailUiEvent.NavigateToClassResult -> onNavigateToClassResult(event.classId)

                is ClassDetailUiEvent.NavigateToClassShare -> onNavigateToClassShare(event.classId)

                ClassDetailUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))

                ClassDetailUiEvent.ShowActionFailedToast -> toastState.show(getString(Res.string.toast_action_failed))

                ClassDetailUiEvent.ShowClassClosedToast -> toastState.show(getString(Res.string.class_edit_closed_toast))

                ClassDetailUiEvent.ShowBattleClosedToast -> toastState.show(getString(Res.string.class_detail_deadline_passed))

                ClassDetailUiEvent.ShowNotParticipatingToast -> toastState.show(getString(Res.string.class_detail_not_participating))
            }
        }
    }

    ClassDetailContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun ClassDetailContent(
    uiState: ClassDetailUiState,
    onAction: (ClassDetailUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    val classInfo = uiState.classInfo

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        PickeTopAppBar(
            backgroundColor = backgroundColor,
            title = PickeTopAppBarTitle.Center(stringResource(Res.string.class_detail_title)),
            onBackClick = { onAction(ClassDetailUiAction.BackClick) },
            titleColor = PickeTheme.colors.textSubtler
        ) {
            PickeTopAppBarAction(
                icon = Res.drawable.ic_more,
                contentDescription = stringResource(Res.string.more),
                onClick = { onAction(ClassDetailUiAction.MoreClick) },
                enabled = classInfo != null
            )
        }

        when {
            uiState.isLoading -> ClassDetailSkeleton(modifier = Modifier.weight(1f))

            classInfo != null -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(SpacingTokens.s16)
                ) {
                    ClassDetailHeaderSection(
                        isInProgress = classInfo.isInProgress,
                        title = classInfo.title
                    )

                    Spacer(modifier = Modifier.height(SpacingTokens.s16))
                    ClassDetailInfoSection(
                        activeMemberCount = classInfo.activeMemberCount,
                        deadline = classInfo.deadline,
                        isOwner = classInfo.isOwner,
                        onMemberClick = { onAction(ClassDetailUiAction.MemberClick) },
                        onDeadlineEditClick = { onAction(ClassDetailUiAction.DeadlineEditClick) }
                    )

                    uiState.battle?.let { battle ->
                        Spacer(modifier = Modifier.height(SpacingTokens.s20))
                        ClassDetailBattleSection(battle = battle)
                    }

                    Spacer(modifier = Modifier.height(SpacingTokens.s20))
                    ClassDetailActionSection(
                        onBattleClick = { onAction(ClassDetailUiAction.BattleClick) },
                        onResultClick = { onAction(ClassDetailUiAction.ResultClick) }
                    )
                }
            }

            else -> {
                PickeLoadFailedSection(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(SpacingTokens.s16)
                )
            }
        }
    }

    if (uiState.isManageSheetVisible && classInfo != null) {
        ClassManageSheet(
            isOwner = classInfo.isOwner,
            onEditClick = { onAction(ClassDetailUiAction.ManageEditClick) },
            onShareCodeClick = { onAction(ClassDetailUiAction.ManageShareCodeClick) },
            onDeleteClick = { onAction(ClassDetailUiAction.ManageDeleteClick) },
            onLeaveClick = { onAction(ClassDetailUiAction.ManageLeaveClick) },
            onDismiss = { onAction(ClassDetailUiAction.ManageSheetDismiss) }
        )
    }

    if (uiState.isDeleteDialogVisible) {
        PickeConfirmDialog(
            message = stringResource(Res.string.class_delete_confirm),
            onConfirm = { onAction(ClassDetailUiAction.DeleteConfirm) },
            onDismiss = { onAction(ClassDetailUiAction.DeleteDialogDismiss) },
            confirmText = stringResource(Res.string.class_delete)
        )
    }

    if (uiState.isLeaveDialogVisible) {
        PickeConfirmDialog(
            message = stringResource(Res.string.class_leave_confirm),
            onConfirm = { onAction(ClassDetailUiAction.LeaveConfirm) },
            onDismiss = { onAction(ClassDetailUiAction.LeaveDialogDismiss) },
            confirmText = stringResource(Res.string.class_leave)
        )
    }
}

@Composable
private fun ClassDetailHeaderSection(
    isInProgress: Boolean,
    title: String,
    modifier: Modifier = Modifier
) {
    val statusTextRes =
        if (isInProgress) Res.string.my_class_status_in_progress else Res.string.my_class_status_ended
    val statusColor = if (isInProgress) PickeBadgeColor.SECONDARY else PickeBadgeColor.TERTIARY

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
    ) {
        PickeBadge(
            text = stringResource(statusTextRes),
            color = statusColor,
            horizontalPadding = SpacingTokens.s4
        )

        Text(
            text = title,
            color = PickeTheme.colors.textSubtler,
            style = PickeTheme.typography.headingXl
        )
    }
}

@Composable
private fun ClassDetailInfoSection(
    activeMemberCount: Int,
    deadline: LocalDateTime?,
    isOwner: Boolean,
    onMemberClick: () -> Unit,
    onDeadlineEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val deadlineText = rememberClassDeadlineText(deadline)

    val deadlineDescription = if (deadlineText.isNotEmpty()) {
        stringResource(Res.string.class_deadline_until, deadlineText)
    } else {
        ""
    }
    val deadlineActionText = if (isOwner) stringResource(Res.string.class_detail_edit) else null
    val shape = RoundedCornerShape(RadiusTokens.default)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(color = PickeTheme.colors.colorSurfaceWhite, shape = shape)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.colorBorderBeige,
                shape = shape
            )
            .padding(horizontal = SpacingTokens.s16, vertical = SpacingTokens.s6)
    ) {
        ClassDetailInfoRow(
            title = stringResource(Res.string.class_detail_member),
            description = stringResource(Res.string.class_detail_member_count, activeMemberCount),
            actionText = stringResource(Res.string.my_class_view),
            onActionClick = onMemberClick
        )

        HorizontalDivider(
            thickness = ComponentNumberTokens.borderWidthRegular,
            color = PickeTheme.colors.colorBorderBeige
        )

        ClassDetailInfoRow(
            title = stringResource(Res.string.class_setting_deadline_label),
            description = deadlineDescription,
            actionText = deadlineActionText,
            onActionClick = onDeadlineEditClick
        )
    }
}

@Composable
private fun ClassDetailBattleSection(
    battle: ClassBattleUiModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
    ) {
        Text(
            text = stringResource(Res.string.class_detail_this_battle),
            color = PickeTheme.colors.colorTextMuted,
            style = PickeTheme.typography.bodySmSemiBold
        )

        ClassDetailBattleCard(battle = battle)
    }
}

@Composable
private fun ClassDetailActionSection(
    onBattleClick: () -> Unit,
    onResultClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
    ) {
        PickeButton(
            text = stringResource(Res.string.class_detail_join_battle),
            onClick = onBattleClick,
            backgroundColor = PickeTheme.colors.colorButtonSecondaryFill,
            textColor = PickeTheme.colors.buttonSecondaryTextDefault
        )
        PickeButton(
            text = stringResource(Res.string.class_detail_view_result),
            onClick = onResultClick
        )
    }
}

@Preview(name = "운영자", showBackground = true)
@Composable
private fun ClassDetailContentOperatorPreview() {
    val classItem = DummyData.dummyMyClasses.first()

    PickeTheme {
        ClassDetailContent(
            uiState = ClassDetailUiState(
                isLoading = false,
                classInfo = ClassDetailInfoUiModel(
                    isOwner = true,
                    isInProgress = classItem.isInProgress,
                    title = classItem.title,
                    activeMemberCount = classItem.activeMemberCount,
                    deadline = classItem.deadline
                ),
                battle = DummyData.dummyClassBattles.first()
            ),
            onAction = {}
        )
    }
}

@Preview(name = "참여자", showBackground = true)
@Composable
private fun ClassDetailContentMemberPreview() {
    val classItem = DummyData.dummyMyClasses.first()

    PickeTheme {
        ClassDetailContent(
            uiState = ClassDetailUiState(
                isLoading = false,
                classInfo = ClassDetailInfoUiModel(
                    isOwner = false,
                    isInProgress = classItem.isInProgress,
                    title = classItem.title,
                    activeMemberCount = classItem.activeMemberCount,
                    deadline = classItem.deadline
                ),
                battle = DummyData.dummyClassBattles.first()
            ),
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중", showBackground = true)
@Composable
private fun ClassDetailContentLoadingPreview() {
    PickeTheme {
        ClassDetailContent(
            uiState = ClassDetailUiState(),
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패", showBackground = true)
@Composable
private fun ClassDetailContentLoadFailedPreview() {
    PickeTheme {
        ClassDetailContent(
            uiState = ClassDetailUiState(isLoading = false),
            onAction = {}
        )
    }
}