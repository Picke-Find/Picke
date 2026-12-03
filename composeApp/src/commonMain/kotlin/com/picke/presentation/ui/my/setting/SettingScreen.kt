package com.picke.presentation.ui.my.setting

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.my.component.MyPageMenuItem
import com.picke.presentation.ui.my.setting.model.SettingUiAction
import com.picke.presentation.ui.my.setting.model.SettingUiEvent
import com.picke.presentation.ui.my.setting.policy.PolicyViewerHost
import com.picke.presentation.ui.my.setting.policy.model.PolicyDocument
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.my_setting
import com.picke.resources.setting_menu_privacy
import com.picke.resources.setting_menu_terms
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingViewModel = koinViewModel()
) {
    PolicyViewerHost { openPolicy ->
        LaunchedEffect(Unit) {
            viewModel.uiEvent.collect { event ->
                when (event) {
                    SettingUiEvent.NavigateBack -> onNavigateBack()

                    is SettingUiEvent.OpenPolicy -> openPolicy(event.document)
                }
            }
        }

        SettingContent(
            onAction = viewModel::onAction,
            modifier = modifier
        )
    }
}

@Composable
private fun SettingContent(
    onAction: (SettingUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        PickeTopAppBar(
            backgroundColor = backgroundColor,
            title = PickeTopAppBarTitle.Center(stringResource(Res.string.my_setting)),
            onBackClick = { onAction(SettingUiAction.BackClick) },
            titleColor = PickeTheme.colors.textSubtler
        )

        SettingMenuSection(onAction = onAction)
    }
}

@Composable
private fun SettingMenuSection(
    onAction: (SettingUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(top = SpacingTokens.s12)) {
        MyPageMenuItem(
            title = stringResource(Res.string.setting_menu_privacy),
            onClick = { onAction(SettingUiAction.PolicyClick(PolicyDocument.PRIVACY_POLICY)) }
        )
        MyPageMenuItem(
            title = stringResource(Res.string.setting_menu_terms),
            onClick = { onAction(SettingUiAction.PolicyClick(PolicyDocument.TERMS_OF_SERVICE)) }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingContentPreview() {
    PickeTheme {
        SettingContent(onAction = {})
    }
}