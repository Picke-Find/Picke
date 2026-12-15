package com.picke.presentation.ui.my.setting.alarm

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.notification.NotificationPermissionChecker
import com.picke.presentation.notification.rememberNotificationPermissionChecker
import com.picke.presentation.notification.rememberNotificationPermissionLauncher
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.my.setting.alarm.component.AlarmSettingItem
import com.picke.presentation.ui.my.setting.alarm.component.SettingAlarmSkeleton
import com.picke.presentation.ui.my.setting.alarm.model.NotificationSetting
import com.picke.presentation.ui.my.setting.alarm.model.NotificationSettingCategory
import com.picke.presentation.ui.my.setting.alarm.model.NotificationSettingsUiModel
import com.picke.presentation.ui.my.setting.alarm.model.SettingAlarmUiAction
import com.picke.presentation.ui.my.setting.alarm.model.SettingAlarmUiEvent
import com.picke.presentation.ui.my.setting.alarm.model.SettingAlarmUiState
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.my_setting_alarm
import com.picke.resources.setting_alarm_category_function
import com.picke.resources.setting_alarm_category_marketing
import com.picke.resources.setting_alarm_category_social
import com.picke.resources.setting_alarm_like_desc
import com.picke.resources.setting_alarm_like_title
import com.picke.resources.setting_alarm_marketing_desc
import com.picke.resources.setting_alarm_marketing_title
import com.picke.resources.setting_alarm_new_battle_desc
import com.picke.resources.setting_alarm_new_battle_title
import com.picke.resources.setting_alarm_new_comment_desc
import com.picke.resources.setting_alarm_new_comment_title
import com.picke.resources.setting_alarm_reply_desc
import com.picke.resources.setting_alarm_reply_title
import com.picke.resources.setting_alarm_vote_result_desc
import com.picke.resources.setting_alarm_vote_result_title
import com.picke.resources.toast_action_failed
import com.picke.resources.toast_load_failed
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun SettingAlarmScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    notificationPermissionChecker: NotificationPermissionChecker = rememberNotificationPermissionChecker(),
    viewModel: SettingAlarmViewModel = koinViewModel(parameters = {
        parametersOf(notificationPermissionChecker)
    })
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    val notificationPermissionLauncher = rememberNotificationPermissionLauncher(
        onResult = { isGranted ->
            viewModel.onAction(SettingAlarmUiAction.NotificationPermissionResultReceive(isGranted))
        }
    )

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                SettingAlarmUiEvent.NavigateBack -> onNavigateBack()

                SettingAlarmUiEvent.RequestNotificationPermission -> notificationPermissionLauncher.launch()

                SettingAlarmUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))

                SettingAlarmUiEvent.ShowActionFailedToast -> toastState.show(getString(Res.string.toast_action_failed))
            }
        }
    }

    SettingAlarmContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun SettingAlarmContent(
    uiState: SettingAlarmUiState,
    onAction: (SettingAlarmUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    val settings = uiState.settings

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        PickeTopAppBar(
            backgroundColor = backgroundColor,
            title = PickeTopAppBarTitle.Center(stringResource(Res.string.my_setting_alarm)),
            onBackClick = { onAction(SettingAlarmUiAction.BackClick) },
            titleColor = PickeTheme.colors.textSubtler
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            when {
                uiState.isLoading -> SettingAlarmSkeleton()

                settings != null -> {
                    SettingAlarmListSection(
                        settings = settings,
                        onSettingToggle = { setting, isEnabled ->
                            onAction(SettingAlarmUiAction.SettingToggle(setting, isEnabled))
                        }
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
}

@Composable
private fun SettingAlarmListSection(
    settings: NotificationSettingsUiModel,
    onSettingToggle: (NotificationSetting, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingTokens.s16, vertical = SpacingTokens.s20),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s20)
    ) {
        NotificationSettingCategory.entries.forEach { category ->
            Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4)) {
                Text(
                    text = stringResource(category.titleRes()),
                    color = PickeTheme.colors.colorTextMuted,
                    style = PickeTheme.typography.bodyXxsSemiBold
                )

                Column {
                    NotificationSetting.of(category).forEach { setting ->
                        AlarmSettingItem(
                            title = stringResource(setting.titleRes()),
                            description = stringResource(setting.descriptionRes()),
                            isChecked = settings.isEnabled(setting),
                            onCheckedChange = { isEnabled -> onSettingToggle(setting, isEnabled) }
                        )
                    }
                }
            }
        }
    }
}

private fun NotificationSettingCategory.titleRes(): StringResource = when (this) {
    NotificationSettingCategory.FUNCTION -> Res.string.setting_alarm_category_function

    NotificationSettingCategory.SOCIAL -> Res.string.setting_alarm_category_social

    NotificationSettingCategory.MARKETING -> Res.string.setting_alarm_category_marketing
}

private fun NotificationSetting.titleRes(): StringResource = when (this) {
    NotificationSetting.NEW_BATTLE -> Res.string.setting_alarm_new_battle_title

    NotificationSetting.BATTLE_RESULT -> Res.string.setting_alarm_vote_result_title

    NotificationSetting.COMMENT_REPLY -> Res.string.setting_alarm_reply_title

    NotificationSetting.NEW_COMMENT -> Res.string.setting_alarm_new_comment_title

    NotificationSetting.CONTENT_LIKE -> Res.string.setting_alarm_like_title

    NotificationSetting.MARKETING_EVENT -> Res.string.setting_alarm_marketing_title
}

private fun NotificationSetting.descriptionRes(): StringResource = when (this) {
    NotificationSetting.NEW_BATTLE -> Res.string.setting_alarm_new_battle_desc

    NotificationSetting.BATTLE_RESULT -> Res.string.setting_alarm_vote_result_desc

    NotificationSetting.COMMENT_REPLY -> Res.string.setting_alarm_reply_desc

    NotificationSetting.NEW_COMMENT -> Res.string.setting_alarm_new_comment_desc

    NotificationSetting.CONTENT_LIKE -> Res.string.setting_alarm_like_desc

    NotificationSetting.MARKETING_EVENT -> Res.string.setting_alarm_marketing_desc
}

@Preview(showBackground = true)
@Composable
private fun SettingAlarmContentPreview() {
    PickeTheme {
        SettingAlarmContent(
            uiState = SettingAlarmUiState(
                isLoading = false,
                settings = DummyData.dummyNotificationSettings
            ),
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingAlarmContentLoadingPreview() {
    PickeTheme {
        SettingAlarmContent(
            uiState = SettingAlarmUiState(),
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingAlarmContentLoadFailedPreview() {
    PickeTheme {
        SettingAlarmContent(
            uiState = SettingAlarmUiState(isLoading = false),
            onAction = {}
        )
    }
}