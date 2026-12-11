package com.picke.presentation.ui.classroom.classmyopinion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.picke.presentation.ui.classroom.classmyopinion.component.ClassMyCommentCard
import com.picke.presentation.ui.classroom.classmyopinion.component.ClassMyOpinionSkeleton
import com.picke.presentation.ui.classroom.classmyopinion.component.ClassMyPerspectiveCard
import com.picke.presentation.ui.classroom.classmyopinion.model.ClassMyCommentUiModel
import com.picke.presentation.ui.classroom.classmyopinion.model.ClassMyOpinionUiAction
import com.picke.presentation.ui.classroom.classmyopinion.model.ClassMyOpinionUiEvent
import com.picke.presentation.ui.classroom.classmyopinion.model.ClassMyOpinionUiState
import com.picke.presentation.ui.classroom.classmyopinion.model.ClassMyPerspectiveUiModel
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.component.pagingItems
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.class_my_opinion_comments
import com.picke.resources.class_my_opinion_replies
import com.picke.resources.class_my_opinion_title
import com.picke.resources.toast_load_failed
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private const val SKELETON_COUNT = 6

@Composable
fun ClassMyOpinionScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ClassMyOpinionViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val comments = viewModel.comments.collectAsLazyPagingItems()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                ClassMyOpinionUiEvent.NavigateBack -> onNavigateBack()

                ClassMyOpinionUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))
            }
        }
    }

    ClassMyOpinionContent(
        uiState = uiState,
        comments = comments,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun ClassMyOpinionContent(
    uiState: ClassMyOpinionUiState,
    comments: LazyPagingItems<ClassMyCommentUiModel>,
    onAction: (ClassMyOpinionUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    val perspectives = uiState.perspectives
    val listPadding = PaddingValues(
        start = SpacingTokens.s16,
        top = SpacingTokens.s16,
        end = SpacingTokens.s16,
        bottom = SpacingTokens.s24
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        PickeTopAppBar(
            backgroundColor = backgroundColor,
            title = PickeTopAppBarTitle.Center(stringResource(Res.string.class_my_opinion_title)),
            onBackClick = { onAction(ClassMyOpinionUiAction.BackClick) }
        )

        when {
            uiState.isLoading -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(listPadding),
                    verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
                ) {
                    repeat(SKELETON_COUNT) {
                        ClassMyOpinionSkeleton()
                    }
                }
            }

            perspectives != null -> {
                ClassMyOpinionListSection(
                    perspectives = perspectives,
                    comments = comments,
                    authorName = uiState.myDisplayName,
                    contentPadding = listPadding,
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

@Composable
private fun ClassMyOpinionListSection(
    perspectives: List<ClassMyPerspectiveUiModel>,
    comments: LazyPagingItems<ClassMyCommentUiModel>,
    authorName: String,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val titleColor = PickeTheme.colors.textDefault
    val titleStyle = PickeTheme.typography.bodyXsSemiBold

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
    ) {
        if (perspectives.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(Res.string.class_my_opinion_comments),
                    modifier = Modifier.padding(bottom = SpacingTokens.s4),
                    color = titleColor,
                    style = titleStyle
                )
            }

            items(
                items = perspectives,
                key = { "perspective_${it.perspectiveId}" }) { perspective ->
                ClassMyPerspectiveCard(perspective = perspective)
            }
        }

        if (comments.itemCount > 0) {
            item {
                val titleTopPadding =
                    if (perspectives.isNotEmpty()) SpacingTokens.s8 else SpacingTokens.s0

                Text(
                    text = stringResource(Res.string.class_my_opinion_replies),
                    modifier = Modifier.padding(top = titleTopPadding, bottom = SpacingTokens.s4),
                    color = titleColor,
                    style = titleStyle
                )
            }
        }

        pagingItems(
            items = comments,
            skeleton = { ClassMyOpinionSkeleton() },
            empty = {}
        ) { comment ->
            ClassMyCommentCard(
                comment = comment,
                authorName = authorName
            )
        }
    }
}

@Preview(name = "댓글·대댓글", showBackground = true)
@Composable
private fun ClassMyOpinionContentPreview() {
    PickeTheme {
        val comments = flowOf(PagingData.from(DummyData.dummyClassMyComments))
            .collectAsLazyPagingItems()

        ClassMyOpinionContent(
            uiState = ClassMyOpinionUiState(
                isLoading = false,
                perspectives = DummyData.dummyClassMyPerspectives,
                myDisplayName = "민지"
            ),
            comments = comments,
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중", showBackground = true)
@Composable
private fun ClassMyOpinionContentLoadingPreview() {
    PickeTheme {
        val comments = flowOf(PagingData.empty<ClassMyCommentUiModel>())
            .collectAsLazyPagingItems()

        ClassMyOpinionContent(
            uiState = ClassMyOpinionUiState(),
            comments = comments,
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패", showBackground = true)
@Composable
private fun ClassMyOpinionContentFailedPreview() {
    PickeTheme {
        val comments = flowOf(PagingData.empty<ClassMyCommentUiModel>())
            .collectAsLazyPagingItems()

        ClassMyOpinionContent(
            uiState = ClassMyOpinionUiState(isLoading = false),
            comments = comments,
            onAction = {}
        )
    }
}