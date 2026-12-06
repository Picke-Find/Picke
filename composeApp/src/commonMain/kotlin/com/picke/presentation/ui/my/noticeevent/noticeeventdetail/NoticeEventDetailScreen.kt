package com.picke.presentation.ui.my.noticeevent.noticeeventdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.my.noticeevent.component.NoticeEventTabBar
import com.picke.presentation.ui.my.noticeevent.model.NoticeEventTab
import com.picke.presentation.ui.my.noticeevent.noticeeventdetail.component.NoticeEventDetailSkeleton
import com.picke.presentation.ui.my.noticeevent.noticeeventdetail.model.NoticeEventDetailUiAction
import com.picke.presentation.ui.my.noticeevent.noticeeventdetail.model.NoticeEventDetailUiEvent
import com.picke.presentation.ui.my.noticeevent.noticeeventdetail.model.NoticeEventDetailUiModel
import com.picke.presentation.ui.my.noticeevent.noticeeventdetail.model.NoticeEventDetailUiState
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.presentation.util.formatDate
import com.picke.resources.Res
import com.picke.resources.notice_event_detail_list_button
import com.picke.resources.notice_event_tab_event
import com.picke.resources.notice_event_tab_notice
import com.picke.resources.toast_load_failed
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NoticeEventDetailScreen(
    onNavigateBack: () -> Unit,
    onNavigateToNoticeEvent: (NoticeEventTab) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NoticeEventDetailViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                NoticeEventDetailUiEvent.NavigateBack -> onNavigateBack()

                is NoticeEventDetailUiEvent.NavigateToNoticeEvent -> onNavigateToNoticeEvent(event.tab)

                NoticeEventDetailUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))
            }
        }
    }

    NoticeEventDetailContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun NoticeEventDetailContent(
    uiState: NoticeEventDetailUiState,
    onAction: (NoticeEventDetailUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige
    val detail = uiState.detail

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        PickeTopAppBar(
            backgroundColor = backgroundColor,
            title = PickeTopAppBarTitle.Center(stringResource(uiState.selectedTab.titleRes())),
            onBackClick = { onAction(NoticeEventDetailUiAction.BackClick) },
            titleColor = PickeTheme.colors.textSubtler
        )

        NoticeEventTabBar(
            selectedTab = uiState.selectedTab,
            onTabSelect = { tab -> onAction(NoticeEventDetailUiAction.TabSelect(tab)) }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(SpacingTokens.s16),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s16),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when {
                uiState.isLoading -> NoticeEventDetailSkeleton()

                detail != null -> {
                    NoticeEventDetailBodySection(detail = detail)

                    PickeButton(
                        text = stringResource(Res.string.notice_event_detail_list_button),
                        onClick = { onAction(NoticeEventDetailUiAction.ListClick) },
                        modifier = Modifier.width(ComponentNumberTokens.buttonPrimarySmallWidth),
                        minHeight = ComponentNumberTokens.buttonPrimarySmallHeight
                    )
                }

                else -> PickeLoadFailedSection(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun NoticeEventDetailBodySection(
    detail: NoticeEventDetailUiModel,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(RadiusTokens.default)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(PickeTheme.colors.colorSurfaceWhite, shape)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.borderBeigeDefault,
                shape = shape
            )
            .padding(SpacingTokens.s16),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)) {
            Text(
                text = detail.title,
                color = PickeTheme.colors.colorTextBasic,
                style = PickeTheme.typography.bodySmMedium
            )
            Text(
                text = formatDate(detail.createdAt),
                color = PickeTheme.colors.textMuted,
                style = PickeTheme.typography.captionLgRegular
            )
        }

        Text(
            text = detail.body,
            color = PickeTheme.colors.colorTextBody,
            style = PickeTheme.typography.bodyXsRegular
        )
    }
}

private fun NoticeEventTab.titleRes(): StringResource = when (this) {
    NoticeEventTab.NOTICE -> Res.string.notice_event_tab_notice
    NoticeEventTab.EVENT -> Res.string.notice_event_tab_event
}

@Preview(showBackground = true)
@Composable
private fun NoticeEventDetailContentPreview() {
    PickeTheme {
        NoticeEventDetailContent(
            uiState = NoticeEventDetailUiState(
                selectedTab = NoticeEventTab.NOTICE,
                isLoading = false,
                detail = DummyData.dummyNoticeEventDetail
            ),
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중", showBackground = true)
@Composable
private fun NoticeEventDetailContentLoadingPreview() {
    PickeTheme {
        NoticeEventDetailContent(
            uiState = NoticeEventDetailUiState(selectedTab = NoticeEventTab.NOTICE),
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패", showBackground = true)
@Composable
private fun NoticeEventDetailContentLoadFailedPreview() {
    PickeTheme {
        NoticeEventDetailContent(
            uiState = NoticeEventDetailUiState(
                selectedTab = NoticeEventTab.NOTICE,
                isLoading = false
            ),
            onAction = {}
        )
    }
}