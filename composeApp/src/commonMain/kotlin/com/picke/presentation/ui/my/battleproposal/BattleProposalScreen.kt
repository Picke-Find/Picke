package com.picke.presentation.ui.my.battleproposal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.component.PickeTextField
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.component.dialog.PickeSingleActionDialog
import com.picke.presentation.ui.my.battleproposal.component.BattleProposalCategoryChip
import com.picke.presentation.ui.my.battleproposal.component.BattleProposalDescriptionField
import com.picke.presentation.ui.my.battleproposal.component.BattleProposalFieldLabel
import com.picke.presentation.ui.my.battleproposal.model.BATTLE_PROPOSAL_DESCRIPTION_MAX_LENGTH
import com.picke.presentation.ui.my.battleproposal.model.BattleProposalCategory
import com.picke.presentation.ui.my.battleproposal.model.BattleProposalUiAction
import com.picke.presentation.ui.my.battleproposal.model.BattleProposalUiEvent
import com.picke.presentation.ui.my.battleproposal.model.BattleProposalUiState
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.battle_proposal_category_label
import com.picke.resources.battle_proposal_description_label
import com.picke.resources.battle_proposal_description_placeholder
import com.picke.resources.battle_proposal_point_shortage_confirm
import com.picke.resources.battle_proposal_point_shortage_message
import com.picke.resources.battle_proposal_point_shortage_sub_message
import com.picke.resources.battle_proposal_submit
import com.picke.resources.battle_proposal_submitted_toast
import com.picke.resources.battle_proposal_title
import com.picke.resources.battle_proposal_topic_label
import com.picke.resources.battle_proposal_topic_placeholder
import com.picke.resources.explore_category_art
import com.picke.resources.explore_category_history
import com.picke.resources.explore_category_literature
import com.picke.resources.explore_category_philosophy
import com.picke.resources.explore_category_science
import com.picke.resources.explore_category_society
import com.picke.resources.toast_action_failed
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun BattleProposalScreen(
    onNavigateBack: () -> Unit,
    onNavigateToExplore: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BattleProposalViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                BattleProposalUiEvent.NavigateBack -> onNavigateBack()

                BattleProposalUiEvent.NavigateToExplore -> onNavigateToExplore()

                BattleProposalUiEvent.ShowSubmittedToast -> toastState.show(getString(Res.string.battle_proposal_submitted_toast))

                BattleProposalUiEvent.ShowActionFailedToast -> toastState.show(getString(Res.string.toast_action_failed))
            }
        }
    }

    BattleProposalContent(
        uiState = uiState,
        descriptionFieldState = viewModel.descriptionFieldState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun BattleProposalContent(
    uiState: BattleProposalUiState,
    descriptionFieldState: TextFieldState,
    onAction: (BattleProposalUiAction) -> Unit,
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
            title = PickeTopAppBarTitle.Center(stringResource(Res.string.battle_proposal_title)),
            onBackClick = { onAction(BattleProposalUiAction.BackClick) },
            titleColor = PickeTheme.colors.textSubtler
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SpacingTokens.s16, vertical = SpacingTokens.s20),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s20)
        ) {
            BattleProposalCategorySection(
                selectedCategories = uiState.selectedCategories,
                onCategoryClick = { category ->
                    onAction(BattleProposalUiAction.CategoryClick(category))
                }
            )

            BattleProposalTopicSection(
                topic = uiState.topic,
                onTopicChange = { topic -> onAction(BattleProposalUiAction.TopicChange(topic)) }
            )

            BattleProposalDescriptionSection(descriptionFieldState = descriptionFieldState)

            PickeButton(
                text = stringResource(Res.string.battle_proposal_submit),
                onClick = {
                    val description = descriptionFieldState.text.toString()
                    onAction(BattleProposalUiAction.SubmitClick(description))
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.isSubmitEnabled
            )
        }
    }

    if (uiState.isPointShortageDialogVisible) {
        PickeSingleActionDialog(
            message = stringResource(Res.string.battle_proposal_point_shortage_message),
            buttonText = stringResource(Res.string.battle_proposal_point_shortage_confirm),
            onConfirm = { onAction(BattleProposalUiAction.PointShortageConfirm) },
            onDismiss = { onAction(BattleProposalUiAction.PointShortageDismiss) },
            subMessage = stringResource(Res.string.battle_proposal_point_shortage_sub_message)
        )
    }
}

@Composable
private fun BattleProposalCategorySection(
    selectedCategories: List<BattleProposalCategory>,
    onCategoryClick: (BattleProposalCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
    ) {
        BattleProposalFieldLabel(
            text = stringResource(Res.string.battle_proposal_category_label),
            isRequired = true
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            BattleProposalCategory.entries.forEach { category ->
                BattleProposalCategoryChip(
                    text = stringResource(category.titleRes()),
                    isSelected = category in selectedCategories,
                    onClick = { onCategoryClick(category) }
                )
            }
        }
    }
}

@Composable
private fun BattleProposalTopicSection(
    topic: String,
    onTopicChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
    ) {
        BattleProposalFieldLabel(
            text = stringResource(Res.string.battle_proposal_topic_label),
            isRequired = true
        )

        PickeTextField(
            value = topic,
            onValueChange = onTopicChange,
            minHeight = ComponentNumberTokens.inputTextfieldHeight,
            textStyle = PickeTheme.typography.bodyXsMedium,
            placeholder = stringResource(Res.string.battle_proposal_topic_placeholder),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            contentPadding = PaddingValues(horizontal = SpacingTokens.s12)
        )
    }
}

@Composable
private fun BattleProposalDescriptionSection(
    descriptionFieldState: TextFieldState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
    ) {
        BattleProposalFieldLabel(
            text = stringResource(Res.string.battle_proposal_description_label),
            isRequired = false
        )

        BattleProposalDescriptionField(
            textFieldState = descriptionFieldState,
            placeholder = stringResource(Res.string.battle_proposal_description_placeholder),
            maxLength = BATTLE_PROPOSAL_DESCRIPTION_MAX_LENGTH
        )
    }
}

private fun BattleProposalCategory.titleRes(): StringResource = when (this) {
    BattleProposalCategory.PHILOSOPHY -> Res.string.explore_category_philosophy
    BattleProposalCategory.LITERATURE -> Res.string.explore_category_literature
    BattleProposalCategory.ART -> Res.string.explore_category_art
    BattleProposalCategory.SCIENCE -> Res.string.explore_category_science
    BattleProposalCategory.SOCIETY -> Res.string.explore_category_society
    BattleProposalCategory.HISTORY -> Res.string.explore_category_history
}

@Preview(showBackground = true)
@Composable
private fun BattleProposalContentPreview() {
    PickeTheme {
        BattleProposalContent(
            uiState = BattleProposalUiState(),
            descriptionFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}

@Preview(name = "입력함", showBackground = true)
@Composable
private fun BattleProposalContentFilledPreview() {
    PickeTheme {
        BattleProposalContent(
            uiState = BattleProposalUiState(
                selectedCategories = listOf(
                    BattleProposalCategory.PHILOSOPHY,
                    BattleProposalCategory.SOCIETY
                ),
                topic = "기본소득은 모두에게 필요할까?"
            ),
            descriptionFieldState = rememberTextFieldState("기술 발전으로 일자리가 줄어드는 시대에 함께 이야기해 보고 싶어요."),
            onAction = {}
        )
    }
}

@Preview(name = "포인트 부족", showBackground = true)
@Composable
private fun BattleProposalContentPointShortagePreview() {
    PickeTheme {
        BattleProposalContent(
            uiState = BattleProposalUiState(isPointShortageDialogVisible = true),
            descriptionFieldState = rememberTextFieldState(),
            onAction = {}
        )
    }
}