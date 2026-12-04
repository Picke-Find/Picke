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
import com.picke.presentation.ui.my.component.CreditCard
import com.picke.presentation.ui.my.component.MyPageMenuItem
import com.picke.presentation.ui.my.component.MyProfileInfo
import com.picke.presentation.ui.my.component.MySkeleton
import com.picke.presentation.ui.my.component.PhilosopherTypeCard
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
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val menuTitles: List<StringResource> = listOf(
    Res.string.my_menu_discussion,
    Res.string.my_menu_content,
    Res.string.my_menu_notice,
    Res.string.my_menu_ticket
)

@Composable
fun MyScreen(
    onNavigateToSetting: () -> Unit,
    onNavigateToPoint: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MyViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                MyUiEvent.NavigateToSetting -> onNavigateToSetting()

                MyUiEvent.NavigateToPoint -> onNavigateToPoint()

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
                    onClick = {}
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
                            onCreditClick = { onAction(MyUiAction.CreditClick) }
                        )

                        Spacer(modifier = Modifier.height(SpacingTokens.s16))
                        MyMenuSection()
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
    onCreditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(horizontal = SpacingTokens.s16)) {
        MyProfileInfo(
            nickname = myPage.profile.nickname,
            userTag = myPage.profile.userTag,
            imageUrl = myPage.profile.characterImageUrl
        )

        Spacer(modifier = Modifier.height(SpacingTokens.s16))
        CreditCard(
            credit = myPage.currentPoint,
            onClick = onCreditClick,
            onChargeClick = {}
        )

        Spacer(modifier = Modifier.height(SpacingTokens.s16))
        PhilosopherTypeCard(
            philosopher = myPage.philosopher,
            onClick = {}
        )
    }
}

@Composable
private fun MyMenuSection(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        menuTitles.forEach { title ->
            MyPageMenuItem(
                title = stringResource(title),
                onClick = {}
            )
        }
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