package com.picke.presentation.ui.classroom.classcreate

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.picke.presentation.ui.classroom.classcreate.component.ClassMethodGuideSheet
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateConditionUiState
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateDialog
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateMethod
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateSelectionUiState
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateSettingUiState
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateStep
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateUiAction
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateUiEvent
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateUiState
import com.picke.presentation.ui.classroom.classcreate.step.ClassCreateConditionStep
import com.picke.presentation.ui.classroom.classcreate.step.ClassCreateMethodStep
import com.picke.presentation.ui.classroom.classcreate.step.ClassCreateSelectionStep
import com.picke.presentation.ui.classroom.classcreate.step.ClassCreateSettingStep
import com.picke.presentation.ui.classroom.component.deadline.ClassDeadlineSheet
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.component.PickeHeadline
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.component.dialog.PickeSingleActionDialog
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.class_create_battle_description
import com.picke.resources.class_create_battle_headline
import com.picke.resources.class_create_description
import com.picke.resources.class_create_dialog_battle_search_failed
import com.picke.resources.class_create_dialog_class_creation_failed
import com.picke.resources.class_create_dialog_expired
import com.picke.resources.class_create_dialog_topic_clarification_needed
import com.picke.resources.class_create_dialog_topic_generating
import com.picke.resources.class_create_dialog_topic_generation_failed
import com.picke.resources.class_create_dialog_topic_rate_limited
import com.picke.resources.class_create_headline
import com.picke.resources.class_create_method_description
import com.picke.resources.class_create_method_headline
import com.picke.resources.class_create_question_description
import com.picke.resources.class_create_question_headline
import com.picke.resources.class_create_recommend
import com.picke.resources.class_create_select_battle
import com.picke.resources.class_create_selection_title
import com.picke.resources.class_create_set_topic
import com.picke.resources.class_create_title
import com.picke.resources.class_create_toast_topic_suggest_limit
import com.picke.resources.class_setting_create
import com.picke.resources.class_setting_headline
import com.picke.resources.class_setting_title
import com.picke.resources.dialog_ok
import com.picke.resources.toast_load_failed
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ClassCreateScreen(
    onNavigateBack: () -> Unit,
    onNavigateToClassBattlePreview: (Long) -> Unit,
    onNavigateToClassShare: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ClassCreateViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current
    val navigationEventState = rememberNavigationEventState(NavigationEventInfo.None)

    NavigationBackHandler(
        state = navigationEventState,
        onBackCompleted = { viewModel.onAction(ClassCreateUiAction.BackClick) }
    )

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                ClassCreateUiEvent.NavigateBack -> onNavigateBack()

                is ClassCreateUiEvent.NavigateToBattlePreview -> {
                    onNavigateToClassBattlePreview(event.battleId)
                }

                is ClassCreateUiEvent.NavigateToClassShare -> onNavigateToClassShare(event.classId)

                ClassCreateUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))

                ClassCreateUiEvent.ShowTopicSuggestLimitToast -> toastState.show(getString(Res.string.class_create_toast_topic_suggest_limit))
            }
        }
    }

    ClassCreateContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun ClassCreateContent(
    uiState: ClassCreateUiState,
    onAction: (ClassCreateUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige
    val isSelectionStep = uiState.step == ClassCreateStep.SELECTION
    val headlineSpacing = if (isSelectionStep) SpacingTokens.s20 else SpacingTokens.s32

    val descriptionRes = uiState.step.descriptionRes(uiState.isAiMethod)

    Scaffold(
        modifier = modifier
            .background(backgroundColor)
            .systemBarsPadding(),
        topBar = {
            PickeTopAppBar(
                backgroundColor = backgroundColor,
                title = PickeTopAppBarTitle.Center(stringResource(uiState.step.titleRes())),
                onBackClick = { onAction(ClassCreateUiAction.BackClick) },
                titleColor = PickeTheme.colors.textSubtler
            )
        },
        bottomBar = {
            PickeButton(
                text = stringResource(uiState.step.nextButtonRes()),
                onClick = { onAction(ClassCreateUiAction.NextClick) },
                modifier = Modifier.padding(
                    start = SpacingTokens.s16,
                    end = SpacingTokens.s16,
                    bottom = SpacingTokens.s16
                ),
                enabled = uiState.isNextEnabled
            )
        },
        containerColor = backgroundColor,
        contentWindowInsets = WindowInsets(0.dp)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(SpacingTokens.s16)
        ) {
            if (descriptionRes != null) {
                PickeHeadline(
                    title = stringResource(uiState.step.headlineRes(uiState.isAiMethod)),
                    description = stringResource(descriptionRes)
                )
            } else {
                Text(
                    text = stringResource(uiState.step.headlineRes(uiState.isAiMethod)),
                    color = PickeTheme.colors.textDefault,
                    style = PickeTheme.typography.headingXl
                )
            }

            Spacer(modifier = Modifier.height(headlineSpacing))
            when (uiState.step) {
                ClassCreateStep.METHOD -> {
                    ClassCreateMethodStep(
                        selectedMethod = uiState.method,
                        onMethodSelect = { method ->
                            onAction(ClassCreateUiAction.MethodSelect(method))
                        },
                        onGuideClick = { method ->
                            onAction(ClassCreateUiAction.GuideClick(method))
                        }
                    )
                }

                ClassCreateStep.CONDITION -> {
                    ClassCreateConditionStep(
                        state = uiState.condition,
                        isAiMethod = uiState.isAiMethod,
                        onTopicChange = { topic ->
                            onAction(ClassCreateUiAction.TopicChange(topic))
                        },
                        onLevelSelect = { level ->
                            onAction(ClassCreateUiAction.LevelSelect(level))
                        },
                        onCategorySelect = { category ->
                            onAction(ClassCreateUiAction.CategorySelect(category))
                        }
                    )
                }

                ClassCreateStep.SELECTION -> {
                    ClassCreateSelectionStep(
                        state = uiState.selection,
                        conditions = uiState.condition.labels(),
                        isLoading = uiState.isSelectionLoading,
                        isEmpty = uiState.isRecommendationEmpty,
                        isAiMethod = uiState.isAiMethod,
                        onEditConditionClick = { onAction(ClassCreateUiAction.EditConditionClick) },
                        onBattleSelect = { battle ->
                            onAction(ClassCreateUiAction.BattleSelect(battle))
                        },
                        onBattlePreviewClick = { battleId ->
                            onAction(ClassCreateUiAction.BattlePreviewClick(battleId))
                        }
                    )
                }

                ClassCreateStep.SETTING -> {
                    ClassCreateSettingStep(
                        state = uiState.setting,
                        selectedBattle = uiState.selection.selectedBattle,
                        onClassNameChange = { name ->
                            onAction(ClassCreateUiAction.ClassNameChange(name))
                        },
                        onDeadlineToggle = { isEnabled ->
                            onAction(ClassCreateUiAction.DeadlineToggle(isEnabled))
                        },
                        onDeadlineClick = { onAction(ClassCreateUiAction.DeadlineFieldClick) },
                        onCommentRequiredToggle = { isRequired ->
                            onAction(ClassCreateUiAction.CommentRequiredToggle(isRequired))
                        },
                        onOperatorParticipationToggle = { isParticipating ->
                            onAction(ClassCreateUiAction.OperatorParticipationToggle(isParticipating))
                        }
                    )
                }
            }
        }
    }

    uiState.guideMethod?.let { method ->
        ClassMethodGuideSheet(
            method = method,
            onDismiss = { onAction(ClassCreateUiAction.GuideSheetDismiss) }
        )
    }

    if (uiState.setting.isDeadlineSheetVisible) {
        ClassDeadlineSheet(
            deadline = uiState.setting.deadline,
            onConfirm = { selected -> onAction(ClassCreateUiAction.DeadlineConfirm(selected)) },
            onDismiss = { onAction(ClassCreateUiAction.DeadlineSheetDismiss) }
        )
    }

    uiState.dialog?.let { dialog ->
        PickeSingleActionDialog(
            message = uiState.clarificationMessage ?: stringResource(dialog.messageRes()),
            buttonText = stringResource(Res.string.dialog_ok),
            onConfirm = { onAction(ClassCreateUiAction.DialogDismiss) },
            onDismiss = { onAction(ClassCreateUiAction.DialogDismiss) }
        )
    }
}

@Composable
private fun ClassCreateConditionUiState.labels(): List<String> {
    val topicLabels = listOf(topic.trim()).filter { it.isNotEmpty() }
    val levelLabel = stringResource(selectedLevel.labelRes)
    val categoryLabels = selectedCategories.map { stringResource(it.labelRes) }

    return topicLabels + levelLabel + categoryLabels
}

private fun ClassCreateStep.titleRes(): StringResource = when (this) {
    ClassCreateStep.METHOD, ClassCreateStep.CONDITION -> Res.string.class_create_title
    ClassCreateStep.SELECTION -> Res.string.class_create_selection_title
    ClassCreateStep.SETTING -> Res.string.class_setting_title
}

private fun ClassCreateStep.headlineRes(isAiMethod: Boolean): StringResource = when (this) {
    ClassCreateStep.METHOD -> Res.string.class_create_method_headline
    ClassCreateStep.CONDITION -> Res.string.class_create_headline
    ClassCreateStep.SELECTION -> if (isAiMethod) Res.string.class_create_question_headline else Res.string.class_create_battle_headline
    ClassCreateStep.SETTING -> Res.string.class_setting_headline
}

private fun ClassCreateStep.descriptionRes(isAiMethod: Boolean): StringResource? = when (this) {
    ClassCreateStep.METHOD -> Res.string.class_create_method_description
    ClassCreateStep.CONDITION -> Res.string.class_create_description
    ClassCreateStep.SELECTION -> if (isAiMethod) Res.string.class_create_question_description else Res.string.class_create_battle_description
    ClassCreateStep.SETTING -> null
}

private fun ClassCreateStep.nextButtonRes(): StringResource = when (this) {
    ClassCreateStep.METHOD -> Res.string.class_create_set_topic
    ClassCreateStep.CONDITION -> Res.string.class_create_recommend
    ClassCreateStep.SELECTION -> Res.string.class_create_select_battle
    ClassCreateStep.SETTING -> Res.string.class_setting_create
}

private fun ClassCreateDialog.messageRes(): StringResource = when (this) {
    ClassCreateDialog.BATTLE_SEARCH_FAILED -> Res.string.class_create_dialog_battle_search_failed
    ClassCreateDialog.TOPIC_GENERATION_FAILED -> Res.string.class_create_dialog_topic_generation_failed
    ClassCreateDialog.TOPIC_CLARIFICATION_NEEDED -> Res.string.class_create_dialog_topic_clarification_needed
    ClassCreateDialog.TOPIC_GENERATING -> Res.string.class_create_dialog_topic_generating
    ClassCreateDialog.TOPIC_RATE_LIMITED -> Res.string.class_create_dialog_topic_rate_limited
    ClassCreateDialog.CLASS_CREATION_FAILED -> Res.string.class_create_dialog_class_creation_failed
    ClassCreateDialog.TICKET_EXPIRED -> Res.string.class_create_dialog_expired
}

@Preview(name = "방식 선택", showBackground = true)
@Composable
private fun ClassCreateContentPreview() {
    PickeTheme {
        ClassCreateContent(
            uiState = ClassCreateUiState(
                setting = ClassCreateSettingUiState(deadline = DummyData.dummyClassDeadline)
            ),
            onAction = {}
        )
    }
}

@Preview(name = "조건 입력", showBackground = true)
@Composable
private fun ClassCreateContentConditionPreview() {
    PickeTheme {
        ClassCreateContent(
            uiState = ClassCreateUiState(
                step = ClassCreateStep.CONDITION,
                setting = ClassCreateSettingUiState(deadline = DummyData.dummyClassDeadline)
            ),
            onAction = {}
        )
    }
}

@Preview(name = "추천 배틀", showBackground = true)
@Composable
private fun ClassCreateContentSelectionPreview() {
    val battles = DummyData.dummyClassBattles

    PickeTheme {
        ClassCreateContent(
            uiState = ClassCreateUiState(
                step = ClassCreateStep.SELECTION,
                selection = ClassCreateSelectionUiState(
                    battles = battles,
                    selectedBattle = battles.first()
                ),
                setting = ClassCreateSettingUiState(deadline = DummyData.dummyClassDeadline)
            ),
            onAction = {}
        )
    }
}

@Preview(name = "클래스 설정", showBackground = true)
@Composable
private fun ClassCreateContentSettingPreview() {
    val battle = DummyData.dummyClassBattles.first()

    PickeTheme {
        ClassCreateContent(
            uiState = ClassCreateUiState(
                step = ClassCreateStep.SETTING,
                selection = ClassCreateSelectionUiState(
                    battles = listOf(battle),
                    selectedBattle = battle
                ),
                setting = ClassCreateSettingUiState(deadline = DummyData.dummyClassDeadline)
            ),
            onAction = {}
        )
    }
}

@Preview(name = "AI 질문 추천", showBackground = true)
@Composable
private fun ClassCreateContentQuestionPreview() {
    val battle = DummyData.dummyClassBattles.first()
    val candidates = listOf(
        battle.copy(isAiQuestion = true, candidateId = 1L),
        battle.copy(isAiQuestion = true, candidateId = 2L)
    )

    PickeTheme {
        ClassCreateContent(
            uiState = ClassCreateUiState(
                step = ClassCreateStep.SELECTION,
                method = ClassCreateMethod.AI_TOPIC,
                selection = ClassCreateSelectionUiState(
                    battles = candidates,
                    selectedBattle = candidates.first()
                ),
                setting = ClassCreateSettingUiState(deadline = DummyData.dummyClassDeadline)
            ),
            onAction = {}
        )
    }
}

@Preview(name = "배틀 검색 실패", showBackground = true)
@Composable
private fun ClassCreateContentDialogPreview() {
    PickeTheme {
        ClassCreateContent(
            uiState = ClassCreateUiState(
                step = ClassCreateStep.CONDITION,
                setting = ClassCreateSettingUiState(deadline = DummyData.dummyClassDeadline),
                dialog = ClassCreateDialog.BATTLE_SEARCH_FAILED
            ),
            onAction = {}
        )
    }
}