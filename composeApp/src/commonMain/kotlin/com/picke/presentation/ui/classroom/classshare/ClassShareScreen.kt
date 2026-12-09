package com.picke.presentation.ui.classroom.classshare

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.config.AppConfig
import com.picke.presentation.share.ContentSharer
import com.picke.presentation.share.rememberContentSharer
import com.picke.presentation.ui.classroom.classshare.component.ClassShareCopyButton
import com.picke.presentation.ui.classroom.classshare.component.ClassShareSkeleton
import com.picke.presentation.ui.classroom.classshare.model.ClassShareInfoUiModel
import com.picke.presentation.ui.classroom.classshare.model.ClassShareUiAction
import com.picke.presentation.ui.classroom.classshare.model.ClassShareUiEvent
import com.picke.presentation.ui.classroom.classshare.model.ClassShareUiState
import com.picke.presentation.ui.classroom.component.ClassBattleCard
import com.picke.presentation.ui.classroom.component.rememberClassDeadlineText
import com.picke.presentation.ui.classroom.model.ClassBattleUiModel
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.component.PickeHeadline
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.class_join_code_label
import com.picke.resources.class_setting_selected_battle
import com.picke.resources.class_share_code_action
import com.picke.resources.class_share_code_copied
import com.picke.resources.class_share_code_message
import com.picke.resources.class_share_deadline
import com.picke.resources.class_share_description
import com.picke.resources.class_share_go_to_class
import com.picke.resources.class_share_headline
import com.picke.resources.class_share_invite_copied
import com.picke.resources.class_share_sheet_title
import com.picke.resources.class_share_title
import com.picke.resources.toast_action_failed
import com.picke.resources.toast_load_failed
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private object ClassShareScreenDimens {
    val bottomButtonTopPadding = 10.dp
}

@Composable
fun ClassShareScreen(
    onNavigateBack: () -> Unit,
    onNavigateToMyClass: () -> Unit,
    modifier: Modifier = Modifier,
    contentSharer: ContentSharer = rememberContentSharer(),
    viewModel: ClassShareViewModel = koinViewModel(parameters = { parametersOf(contentSharer) })
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                ClassShareUiEvent.NavigateBack -> onNavigateBack()

                ClassShareUiEvent.NavigateToMyClass -> onNavigateToMyClass()

                ClassShareUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))

                ClassShareUiEvent.ShowActionFailedToast -> toastState.show(getString(Res.string.toast_action_failed))

                ClassShareUiEvent.ShowInviteCopiedToast -> toastState.show(getString(Res.string.class_share_invite_copied))

                ClassShareUiEvent.ShowCodeCopiedToast -> toastState.show(getString(Res.string.class_share_code_copied))
            }
        }
    }

    ClassShareContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun ClassShareContent(
    uiState: ClassShareUiState,
    onAction: (ClassShareUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    val classInfo = uiState.classInfo

    Scaffold(
        modifier = modifier
            .background(backgroundColor)
            .systemBarsPadding(),
        topBar = {
            PickeTopAppBar(
                backgroundColor = backgroundColor,
                title = PickeTopAppBarTitle.Center(stringResource(Res.string.class_share_title)),
                onBackClick = { onAction(ClassShareUiAction.BackClick) },
                titleColor = PickeTheme.colors.textSubtler
            )
        },
        bottomBar = {
            ClassShareBottomSection(onGoToClassClick = { onAction(ClassShareUiAction.GoToClassClick) })
        },
        containerColor = backgroundColor,
        contentWindowInsets = WindowInsets(0.dp)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(SpacingTokens.s16),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s32)
        ) {
            PickeHeadline(
                title = stringResource(Res.string.class_share_headline),
                description = stringResource(Res.string.class_share_description),
                isCentered = true
            )

            when {
                uiState.isLoading -> ClassShareSkeleton()

                classInfo != null -> {
                    val shareTitle =
                        stringResource(Res.string.class_share_sheet_title, classInfo.className)
                    val shareText = stringResource(
                        Res.string.class_share_code_message,
                        AppConfig.WEB_BASE_URL,
                        classInfo.className,
                        classInfo.code
                    )
                    val shareAction =
                        ClassShareUiAction.ShareCodeClick(title = shareTitle, text = shareText)

                    ClassShareCodeSection(
                        classInfo = classInfo,
                        onShareCodeClick = { onAction(shareAction) },
                        onCopyCodeClick = { onAction(ClassShareUiAction.CopyCodeClick) }
                    )

                    uiState.battle?.let { battle ->
                        ClassShareBattleSection(battle = battle)
                    }
                }

                else -> PickeLoadFailedSection(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun ClassShareCodeSection(
    classInfo: ClassShareInfoUiModel,
    onShareCodeClick: () -> Unit,
    onCopyCodeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val deadlineText = rememberClassDeadlineText(classInfo.deadline)

    val shape = RoundedCornerShape(RadiusTokens.default)
    val deadlineAlpha = if (classInfo.deadline != null) 1f else 0f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(PickeTheme.colors.surfaceBeigeDefault, shape)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.colorBorderBeige,
                shape = shape
            )
            .padding(SpacingTokens.s24),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s16),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = classInfo.className,
                color = PickeTheme.colors.textDefault,
                style = PickeTheme.typography.headingMd
            )
            Text(
                text = stringResource(Res.string.class_share_deadline, deadlineText),
                modifier = Modifier.alpha(deadlineAlpha),
                color = PickeTheme.colors.textMuted,
                style = PickeTheme.typography.bodySmMedium
            )
            HorizontalDivider(
                modifier = Modifier.padding(top = SpacingTokens.s8),
                thickness = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.colorDividerBeige
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(Res.string.class_join_code_label),
                color = PickeTheme.colors.textMuted,
                style = PickeTheme.typography.bodySmSemiBold
            )
            Text(
                text = classInfo.code,
                color = PickeTheme.colors.textPrimary,
                style = PickeTheme.typography.displayMd
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)) {
            PickeButton(
                text = stringResource(Res.string.class_share_code_action),
                onClick = onShareCodeClick,
                modifier = Modifier.weight(1f),
                backgroundColor = PickeTheme.colors.colorButtonSecondaryFill,
                textColor = PickeTheme.colors.buttonSecondaryTextDefault
            )

            ClassShareCopyButton(onClick = onCopyCodeClick)
        }
    }
}

@Composable
private fun ClassShareBattleSection(
    battle: ClassBattleUiModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
    ) {
        Text(
            text = stringResource(Res.string.class_setting_selected_battle),
            color = PickeTheme.colors.textDefault,
            style = PickeTheme.typography.bodyMdSemiBold
        )

        ClassBattleCard(battle = battle)
    }
}

@Composable
private fun ClassShareBottomSection(
    onGoToClassClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = SpacingTokens.s16,
                top = ClassShareScreenDimens.bottomButtonTopPadding,
                end = SpacingTokens.s16,
                bottom = SpacingTokens.s24
            )
    ) {
        PickeButton(
            text = stringResource(Res.string.class_share_go_to_class),
            onClick = onGoToClassClick
        )
    }
}

@Preview(name = "마감일 있음", showBackground = true)
@Composable
private fun ClassShareContentPreview() {
    val classItem = DummyData.dummyMyClasses.first()

    PickeTheme {
        ClassShareContent(
            uiState = ClassShareUiState(
                isLoading = false,
                classInfo = ClassShareInfoUiModel(
                    className = classItem.title,
                    deadline = classItem.deadline,
                    code = DummyData.dummyClassCode
                ),
                battle = DummyData.dummyClassBattles.first()
            ),
            onAction = {}
        )
    }
}

@Preview(name = "마감일 없음", showBackground = true)
@Composable
private fun ClassShareContentNoDeadlinePreview() {
    val classItem = DummyData.dummyMyClasses.first()

    PickeTheme {
        ClassShareContent(
            uiState = ClassShareUiState(
                isLoading = false,
                classInfo = ClassShareInfoUiModel(
                    className = classItem.title,
                    deadline = null,
                    code = DummyData.dummyClassCode
                ),
                battle = DummyData.dummyClassBattles.first()
            ),
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패", showBackground = true)
@Composable
private fun ClassShareContentLoadFailedPreview() {
    PickeTheme {
        ClassShareContent(
            uiState = ClassShareUiState(isLoading = false),
            onAction = {}
        )
    }
}