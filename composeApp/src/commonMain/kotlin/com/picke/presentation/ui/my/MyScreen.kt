package com.picke.presentation.ui.my

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeAlarmButton
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickePullToRefreshBox
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarAction
import com.picke.presentation.ui.my.component.MyPageMenuItem
import com.picke.presentation.ui.my.component.MyProfileInfo
import com.picke.presentation.ui.my.component.MySkeleton
import com.picke.presentation.ui.my.component.PhilosopherTypeCard
import com.picke.presentation.ui.my.component.PointCard
import com.picke.presentation.ui.my.model.MyPageUiModel
import com.picke.presentation.ui.my.model.MyUiAction
import com.picke.presentation.ui.my.model.MyUiEvent
import com.picke.presentation.ui.my.model.MyUiState
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.ic_setting
import com.picke.resources.my_menu_content
import com.picke.resources.my_menu_discussion
import com.picke.resources.my_menu_notice
import com.picke.resources.my_menu_ticket
import com.picke.resources.my_setting
import com.picke.resources.toast_load_failed
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MyScreen(
    onNavigateToAlarm: () -> Unit,
    onNavigateToSetting: () -> Unit,
    onNavigateToPoint: () -> Unit,
    onNavigateToPhilosopherType: () -> Unit,
    onNavigateToDiscussionHistory: () -> Unit,
    onNavigateToContentHistory: () -> Unit,
    onNavigateToNoticeEvent: () -> Unit,
    onNavigateToTicket: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MyViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                MyUiEvent.NavigateToAlarm -> onNavigateToAlarm()

                MyUiEvent.NavigateToSetting -> onNavigateToSetting()

                MyUiEvent.NavigateToPoint -> onNavigateToPoint()

                MyUiEvent.NavigateToPhilosopherType -> onNavigateToPhilosopherType()

                MyUiEvent.NavigateToDiscussionHistory -> onNavigateToDiscussionHistory()

                MyUiEvent.NavigateToContentHistory -> onNavigateToContentHistory()

                MyUiEvent.NavigateToNoticeEvent -> onNavigateToNoticeEvent()

                MyUiEvent.NavigateToTicket -> onNavigateToTicket()

                MyUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))
            }
        }
    }

    MyContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun MyContent(
    uiState: MyUiState,
    onAction: (MyUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    val scrollState = rememberScrollState()

    val myPage = uiState.myPage

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        PickeTopAppBar(
            backgroundColor = backgroundColor,
            actions = {
                PickeAlarmButton(
                    hasNewNotice = uiState.hasNewNotice,
                    onClick = { onAction(MyUiAction.AlarmClick) }
                )
                PickeTopAppBarAction(
                    icon = Res.drawable.ic_setting,
                    contentDescription = stringResource(Res.string.my_setting),
                    onClick = { onAction(MyUiAction.SettingClick) }
                )
            }
        )

        PickePullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { onAction(MyUiAction.Refresh) },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                when {
                    uiState.isLoading -> MySkeleton()

                    myPage != null -> {
                        MyProfileSection(
                            myPage = myPage,
                            onPointClick = { onAction(MyUiAction.PointClick) },
                            onPhilosopherTypeClick = { onAction(MyUiAction.PhilosopherTypeClick) }
                        )

                        Spacer(modifier = Modifier.height(SpacingTokens.s16))
                        MyMenuSection(onAction = onAction)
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
    }
}

@Composable
private fun MyProfileSection(
    myPage: MyPageUiModel,
    onPointClick: () -> Unit,
    onPhilosopherTypeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(horizontal = SpacingTokens.s16)) {
        MyProfileInfo(
            nickname = myPage.profile.nickname,
            userTag = myPage.profile.userTag,
            imageUrl = myPage.profile.characterImageUrl
        )

        Spacer(modifier = Modifier.height(SpacingTokens.s16))
        PointCard(
            point = myPage.currentPoint,
            onClick = onPointClick,
            onChargeClick = {}
        )

        Spacer(modifier = Modifier.height(SpacingTokens.s16))
        PhilosopherTypeCard(
            philosopher = myPage.philosopher,
            onClick = onPhilosopherTypeClick
        )
    }
}

@Composable
private fun MyMenuSection(
    onAction: (MyUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        MyPageMenuItem(
            title = stringResource(Res.string.my_menu_discussion),
            onClick = { onAction(MyUiAction.DiscussionHistoryClick) }
        )
        MyPageMenuItem(
            title = stringResource(Res.string.my_menu_content),
            onClick = { onAction(MyUiAction.ContentHistoryClick) }
        )
        MyPageMenuItem(
            title = stringResource(Res.string.my_menu_notice),
            onClick = { onAction(MyUiAction.NoticeEventClick) }
        )
        MyPageMenuItem(
            title = stringResource(Res.string.my_menu_ticket),
            onClick = { onAction(MyUiAction.TicketClick) }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MyContentPreview() {
    PickeTheme {
        MyContent(
            uiState = MyUiState(
                isLoading = false,
                hasNewNotice = true,
                myPage = DummyData.dummyMyPage
            ),
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MyContentLoadingPreview() {
    PickeTheme {
        MyContent(
            uiState = MyUiState(),
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MyContentLoadFailedPreview() {
    PickeTheme {
        MyContent(
            uiState = MyUiState(isLoading = false),
            onAction = {}
        )
    }
}