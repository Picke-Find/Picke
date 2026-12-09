package com.picke.presentation.ui.classroom.myclass

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.ui.classroom.component.ClassManageSheet
import com.picke.presentation.ui.classroom.myclass.component.MyClassCard
import com.picke.presentation.ui.classroom.myclass.component.MyClassSkeleton
import com.picke.presentation.ui.classroom.myclass.model.MyClassFilter
import com.picke.presentation.ui.classroom.myclass.model.MyClassUiAction
import com.picke.presentation.ui.classroom.myclass.model.MyClassUiEvent
import com.picke.presentation.ui.classroom.myclass.model.MyClassUiState
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeEmptyState
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickeSortFilterChip
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.component.dialog.PickeConfirmDialog
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.class_delete
import com.picke.resources.class_delete_confirm
import com.picke.resources.class_edit_closed_toast
import com.picke.resources.class_leave
import com.picke.resources.class_leave_confirm
import com.picke.resources.my_class_title
import com.picke.resources.toast_action_failed
import com.picke.resources.toast_load_failed
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private const val MY_CLASS_SKELETON_COUNT = 3

@Composable
fun MyClassScreen(
    onNavigateBack: () -> Unit,
    onNavigateToClassDetail: (Long) -> Unit,
    onNavigateToClassEdit: (Long) -> Unit,
    onNavigateToClassShare: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MyClassViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                MyClassUiEvent.NavigateBack -> onNavigateBack()

                is MyClassUiEvent.NavigateToClassDetail -> onNavigateToClassDetail(event.classId)

                is MyClassUiEvent.NavigateToClassEdit -> onNavigateToClassEdit(event.classId)

                is MyClassUiEvent.NavigateToClassShare -> onNavigateToClassShare(event.classId)

                MyClassUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))

                MyClassUiEvent.ShowActionFailedToast -> toastState.show(getString(Res.string.toast_action_failed))

                MyClassUiEvent.ShowClassClosedToast -> toastState.show(getString(Res.string.class_edit_closed_toast))
            }
        }
    }

    MyClassContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun MyClassContent(
    uiState: MyClassUiState,
    onAction: (MyClassUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    val filteredClasses = uiState.filteredClasses
    val managingClass = uiState.managingClass
    val isDialogVisible = uiState.isDeleteDialogVisible || uiState.isLeaveDialogVisible

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        PickeTopAppBar(
            backgroundColor = backgroundColor,
            title = PickeTopAppBarTitle.Center(stringResource(Res.string.my_class_title)),
            onBackClick = { onAction(MyClassUiAction.BackClick) },
            titleColor = PickeTheme.colors.textSubtler
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                horizontal = SpacingTokens.s16,
                vertical = SpacingTokens.s20
            ),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
        ) {
            when {
                uiState.isLoading -> {
                    item {
                        MyClassFilterSection(
                            selectedFilter = uiState.selectedFilter,
                            onFilterSelect = { filter ->
                                onAction(MyClassUiAction.FilterSelect(filter))
                            }
                        )
                    }

                    items(count = MY_CLASS_SKELETON_COUNT) {
                        MyClassSkeleton()
                    }
                }

                filteredClasses != null -> {
                    item {
                        MyClassFilterSection(
                            selectedFilter = uiState.selectedFilter,
                            onFilterSelect = { filter ->
                                onAction(MyClassUiAction.FilterSelect(filter))
                            }
                        )
                    }

                    if (filteredClasses.isEmpty()) {
                        item {
                            PickeEmptyState(
                                message = stringResource(uiState.selectedFilter.emptyMessageRes),
                                modifier = Modifier.fillParentMaxSize()
                            )
                        }
                    }

                    items(items = filteredClasses, key = { it.id }) { item ->
                        MyClassCard(
                            item = item,
                            onClick = { onAction(MyClassUiAction.ClassClick(item.id)) },
                            onMoreClick = { onAction(MyClassUiAction.MoreClick(item.id)) }
                        )
                    }
                }

                else -> {
                    item {
                        PickeLoadFailedSection(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }

    if (managingClass != null && !isDialogVisible) {
        ClassManageSheet(
            isOwner = managingClass.isOwner,
            onEditClick = { onAction(MyClassUiAction.ManageEditClick) },
            onShareCodeClick = { onAction(MyClassUiAction.ManageShareCodeClick) },
            onDeleteClick = { onAction(MyClassUiAction.ManageDeleteClick) },
            onLeaveClick = { onAction(MyClassUiAction.ManageLeaveClick) },
            onDismiss = { onAction(MyClassUiAction.ManageSheetDismiss) }
        )
    }

    if (uiState.isDeleteDialogVisible) {
        PickeConfirmDialog(
            message = stringResource(Res.string.class_delete_confirm),
            onConfirm = { onAction(MyClassUiAction.DeleteConfirm) },
            onDismiss = { onAction(MyClassUiAction.DeleteDialogDismiss) },
            confirmText = stringResource(Res.string.class_delete)
        )
    }

    if (uiState.isLeaveDialogVisible) {
        PickeConfirmDialog(
            message = stringResource(Res.string.class_leave_confirm),
            onConfirm = { onAction(MyClassUiAction.LeaveConfirm) },
            onDismiss = { onAction(MyClassUiAction.LeaveDialogDismiss) },
            confirmText = stringResource(Res.string.class_leave)
        )
    }
}

@Composable
private fun MyClassFilterSection(
    selectedFilter: MyClassFilter,
    onFilterSelect: (MyClassFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(bottom = SpacingTokens.s8),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
    ) {
        MyClassFilter.entries.forEach { filter ->
            PickeSortFilterChip(
                text = stringResource(filter.labelRes),
                isSelected = selectedFilter == filter,
                onClick = { onFilterSelect(filter) }
            )
        }
    }
}

@Preview(name = "목록", showBackground = true)
@Composable
private fun MyClassContentPreview() {
    PickeTheme {
        MyClassContent(
            uiState = MyClassUiState(
                isLoading = false,
                classes = DummyData.dummyMyClasses
            ),
            onAction = {}
        )
    }
}

@Preview(name = "삭제 확인", showBackground = true)
@Composable
private fun MyClassContentDeleteDialogPreview() {
    PickeTheme {
        MyClassContent(
            uiState = MyClassUiState(
                isLoading = false,
                classes = DummyData.dummyMyClasses,
                managingClassId = DummyData.dummyMyClasses.first().id,
                isDeleteDialogVisible = true
            ),
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중", showBackground = true)
@Composable
private fun MyClassContentLoadingPreview() {
    PickeTheme {
        MyClassContent(
            uiState = MyClassUiState(),
            onAction = {}
        )
    }
}

@Preview(name = "빈 목록", showBackground = true)
@Composable
private fun MyClassContentEmptyPreview() {
    PickeTheme {
        MyClassContent(
            uiState = MyClassUiState(
                isLoading = false,
                classes = emptyList()
            ),
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패", showBackground = true)
@Composable
private fun MyClassContentLoadFailedPreview() {
    PickeTheme {
        MyClassContent(
            uiState = MyClassUiState(isLoading = false),
            onAction = {}
        )
    }
}