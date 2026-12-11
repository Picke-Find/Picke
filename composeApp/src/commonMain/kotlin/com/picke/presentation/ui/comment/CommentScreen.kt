package com.picke.presentation.ui.comment

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.picke.presentation.ui.comment.component.CommentItemCard
import com.picke.presentation.ui.comment.component.CommentListSkeleton
import com.picke.presentation.ui.comment.component.CommentSkeleton
import com.picke.presentation.ui.comment.model.CommentDialog
import com.picke.presentation.ui.comment.model.CommentUiAction
import com.picke.presentation.ui.comment.model.CommentUiEvent
import com.picke.presentation.ui.comment.model.CommentUiModel
import com.picke.presentation.ui.comment.model.CommentUiState
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeCommentInput
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickePullToRefreshBox
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.component.dialog.PickeConfirmDialog
import com.picke.presentation.ui.component.dialog.PickeConfirmDialogStyle
import com.picke.presentation.ui.component.dialog.PickeReportDialog
import com.picke.presentation.ui.component.pagingItems
import com.picke.presentation.ui.perspective.component.PerspectiveItemCard
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.class_comment_delete_blocked
import com.picke.resources.comment_class_closed_message
import com.picke.resources.comment_delete_confirm
import com.picke.resources.comment_input_hint_edit
import com.picke.resources.comment_input_hint_reply
import com.picke.resources.comment_like_own_perspective
import com.picke.resources.comment_like_own_reply
import com.picke.resources.comment_perspective_delete_message
import com.picke.resources.comment_reply_delete_message
import com.picke.resources.comment_reply_title
import com.picke.resources.comment_report_duplicate
import com.picke.resources.comment_report_success
import com.picke.resources.toast_action_failed
import com.picke.resources.toast_load_failed
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CommentScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CommentViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val comments = viewModel.comments.collectAsLazyPagingItems()

    val focusManager = LocalFocusManager.current
    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                CommentUiEvent.NavigateBack -> onNavigateBack()

                CommentUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))

                CommentUiEvent.ShowActionFailedToast -> toastState.show(getString(Res.string.toast_action_failed))

                CommentUiEvent.ShowOwnPerspectiveLikeToast -> toastState.show(getString(Res.string.comment_like_own_perspective))

                CommentUiEvent.ShowOwnCommentLikeToast -> toastState.show(getString(Res.string.comment_like_own_reply))

                CommentUiEvent.ShowPerspectiveRequiredToast -> toastState.show(getString(Res.string.class_comment_delete_blocked))

                CommentUiEvent.ShowReportedToast -> toastState.show(getString(Res.string.comment_report_success))

                CommentUiEvent.ShowAlreadyReportedToast -> toastState.show(getString(Res.string.comment_report_duplicate))

                CommentUiEvent.HideKeyboard -> focusManager.clearFocus()
            }
        }
    }

    CommentContent(
        uiState = uiState,
        comments = comments,
        inputFieldState = viewModel.inputFieldState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun CommentContent(
    uiState: CommentUiState,
    comments: LazyPagingItems<CommentUiModel>,
    inputFieldState: TextFieldState,
    onAction: (CommentUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    val perspective = uiState.perspective
    val isClassClosed = uiState.isClassClosed
    val inputHintRes = commentInputHintRes(
        isClassClosed = isClassClosed,
        isEditing = uiState.editTarget != null
    )
    val inputHint = stringResource(inputHintRes)
    val deleteMessage = if (uiState.dialog == CommentDialog.PerspectiveDelete) {
        Res.string.comment_perspective_delete_message
    } else {
        Res.string.comment_reply_delete_message
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            PickeTopAppBar(
                backgroundColor = backgroundColor,
                modifier = Modifier.statusBarsPadding(),
                title = PickeTopAppBarTitle.Center(stringResource(Res.string.comment_reply_title)),
                onBackClick = { onAction(CommentUiAction.BackClick) }
            )
        },
        bottomBar = {
            PickeCommentInput(
                textFieldState = inputFieldState,
                hintText = inputHint,
                onSubmit = {
                    onAction(CommentUiAction.SubmitClick(inputFieldState.text.toString()))
                },
                editingId = uiState.editingId,
                enabled = !isClassClosed
            )
        },
        containerColor = backgroundColor,
        contentWindowInsets = WindowInsets(0.dp)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading -> CommentSkeleton(modifier = Modifier.weight(1f))

                perspective != null -> {
                    PerspectiveItemCard(
                        item = perspective,
                        contentColor = PickeTheme.colors.textBody,
                        isContentExpanded = true,
                        isReadOnly = isClassClosed,
                        onLikeClick = {
                            val action = CommentUiAction.PerspectiveLikeClick(
                                isLiked = perspective.isLiked,
                                isMine = perspective.isMine
                            )
                            onAction(action)
                        },
                        onEditClick = {
                            onAction(CommentUiAction.PerspectiveEditClick(perspective.content))
                        },
                        onDeleteClick = { onAction(CommentUiAction.PerspectiveDeleteClick) },
                        onReportClick = { onAction(CommentUiAction.PerspectiveReportClick) }
                    )

                    CommentListSection(
                        comments = comments,
                        isRefreshing = uiState.isRefreshing,
                        isClosed = isClassClosed,
                        scrollTargetCommentId = uiState.scrollTargetCommentId,
                        onRefresh = { onAction(CommentUiAction.Refresh) },
                        onLikeClick = { item ->
                            val action = CommentUiAction.CommentLikeClick(
                                commentId = item.commentId,
                                isLiked = item.isLiked,
                                isMine = item.isMine
                            )
                            onAction(action)
                        },
                        onEditClick = { item ->
                            onAction(CommentUiAction.CommentEditClick(item.commentId, item.content))
                        },
                        onDeleteClick = { commentId ->
                            onAction(CommentUiAction.CommentDeleteClick(commentId))
                        },
                        onReportClick = { commentId ->
                            onAction(CommentUiAction.CommentReportClick(commentId))
                        },
                        onScrollTargetConsumed = {
                            onAction(CommentUiAction.ScrollTargetConsume)
                        },
                        modifier = Modifier.weight(1f)
                    )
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
    }

    if (uiState.isDeleteDialogVisible) {
        PickeConfirmDialog(
            message = stringResource(deleteMessage),
            onConfirm = { onAction(CommentUiAction.DeleteConfirm) },
            onDismiss = { onAction(CommentUiAction.DialogDismiss) },
            confirmText = stringResource(Res.string.comment_delete_confirm),
            style = PickeConfirmDialogStyle.HEADING
        )
    }

    if (uiState.isReportDialogVisible) {
        PickeReportDialog(
            onConfirm = { onAction(CommentUiAction.ReportConfirm) },
            onDismiss = { onAction(CommentUiAction.DialogDismiss) }
        )
    }
}

@Composable
private fun CommentListSection(
    comments: LazyPagingItems<CommentUiModel>,
    isRefreshing: Boolean,
    isClosed: Boolean,
    scrollTargetCommentId: Long?,
    onRefresh: () -> Unit,
    onLikeClick: (CommentUiModel) -> Unit,
    onEditClick: (CommentUiModel) -> Unit,
    onDeleteClick: (Long) -> Unit,
    onReportClick: (Long) -> Unit,
    onScrollTargetConsumed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(scrollTargetCommentId, comments.itemCount) {
        if (scrollTargetCommentId == null || comments.itemCount == 0) return@LaunchedEffect

        val index =
            comments.itemSnapshotList.items.indexOfFirst { it.commentId == scrollTargetCommentId }
        if (index >= 0) {
            listState.scrollToItem(index)
            onScrollTargetConsumed()
        } else {
            val lastIndex = comments.itemCount - 1
            comments[lastIndex]
        }
    }

    PickePullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(top = SpacingTokens.s20)
        ) {
            pagingItems(
                items = comments,
                skeleton = { CommentListSkeleton() },
                empty = {}
            ) { item ->
                CommentItemCard(
                    item = item,
                    isReadOnly = isClosed,
                    onLikeClick = { onLikeClick(item) },
                    onEditClick = { onEditClick(item) },
                    onDeleteClick = { onDeleteClick(item.commentId) },
                    onReportClick = { onReportClick(item.commentId) }
                )
            }
        }
    }
}

private fun commentInputHintRes(isClassClosed: Boolean, isEditing: Boolean): StringResource =
    when {
        isClassClosed -> Res.string.comment_class_closed_message
        isEditing -> Res.string.comment_input_hint_edit
        else -> Res.string.comment_input_hint_reply
    }

@Preview(showBackground = true)
@Composable
private fun CommentContentPreview() {
    PickeTheme {
        val comments = flowOf(PagingData.from(DummyData.dummyComments))
            .collectAsLazyPagingItems()

        CommentContent(
            uiState = CommentUiState(
                isLoading = false,
                perspective = DummyData.dummyPerspectives.first()
            ),
            comments = comments,
            inputFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}