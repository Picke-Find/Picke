package com.picke.presentation.ui.scenario.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.scenario.model.ScenarioOptionUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.scenario_option_confirm
import com.picke.resources.scenario_option_guide_select
import com.picke.resources.scenario_option_guide_selected
import org.jetbrains.compose.resources.stringResource

@Composable
fun ScenarioOptionSelector(
    options: List<ScenarioOptionUiModel>,
    selectedOptionId: Long?,
    onOptionConfirm: (ScenarioOptionUiModel) -> Unit,
    modifier: Modifier = Modifier,
    initialPendingOptionId: Long? = null,
    isConfirmEnabled: Boolean = true
) {
    val guideText = if (selectedOptionId == null) {
        stringResource(Res.string.scenario_option_guide_select)
    } else {
        stringResource(Res.string.scenario_option_guide_selected)
    }

    var pendingOptionId by rememberSaveable(options) { mutableStateOf(initialPendingOptionId) }

    val pendingOption = options.find { it.optionId == pendingOptionId }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = SpacingTokens.s12),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = PickeTheme.colors.colorDividerGray
            )
            Text(
                text = guideText,
                color = PickeTheme.colors.colorTextBasic,
                style = PickeTheme.typography.bodyXsSemiBold.copy(fontStyle = FontStyle.Italic)
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = PickeTheme.colors.colorDividerGray
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)) {
            options.forEach { option ->
                ScenarioOptionCard(
                    text = option.label,
                    isSelected = option.optionId == (selectedOptionId ?: pendingOptionId),
                    isEnabled = selectedOptionId == null,
                    onClick = { pendingOptionId = option.optionId }
                )
            }
            if (selectedOptionId == null) {
                PickeButton(
                    text = stringResource(Res.string.scenario_option_confirm),
                    onClick = { if (pendingOption != null) onOptionConfirm(pendingOption) },
                    enabled = pendingOption != null && isConfirmEnabled,
                    minHeight = ComponentNumberTokens.buttonPrimaryMediumHeight,
                    textStyle = PickeTheme.typography.bodyXsSemiBold
                )
            }
        }
    }
}

@Composable
private fun ScenarioOptionCard(
    text: String,
    isSelected: Boolean,
    isEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isSelected) {
        PickeTheme.colors.colorElementBeigeLighter
    } else {
        PickeTheme.colors.colorElementBeigeLight
    }
    val borderColor = if (isSelected) {
        PickeTheme.colors.colorBorderSecondary
    } else {
        PickeTheme.colors.colorBorderBeige
    }
    val textColor =
        if (isSelected) PickeTheme.colors.colorTextBasic else PickeTheme.colors.colorTextMuted

    val shape = RoundedCornerShape(RadiusTokens.default)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(backgroundColor)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = borderColor,
                shape = shape
            )
            .clickable(enabled = isEnabled, onClick = onClick)
            .padding(horizontal = SpacingTokens.s20, vertical = SpacingTokens.s16),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            textAlign = TextAlign.Center,
            style = PickeTheme.typography.bodyXxsMedium
        )
    }
}

@Preview(name = "선택 전", showBackground = true)
@Composable
private fun ScenarioOptionSelectorPreview() {
    PickeTheme {
        ScenarioOptionSelector(
            options = DummyData.dummyPastChoice.options,
            selectedOptionId = null,
            onOptionConfirm = {},
            modifier = Modifier.padding(horizontal = SpacingTokens.s16)
        )
    }
}

@Preview(name = "고르는 중", showBackground = true)
@Composable
private fun ScenarioOptionSelectorPendingPreview() {
    val options = DummyData.dummyPastChoice.options

    PickeTheme {
        ScenarioOptionSelector(
            options = options,
            selectedOptionId = null,
            onOptionConfirm = {},
            modifier = Modifier.padding(horizontal = SpacingTokens.s16),
            initialPendingOptionId = options.first().optionId
        )
    }
}

@Preview(name = "선택한 뒤", showBackground = true)
@Composable
private fun ScenarioOptionSelectorSelectedPreview() {
    val pastChoice = DummyData.dummyPastChoice

    PickeTheme {
        ScenarioOptionSelector(
            options = pastChoice.options,
            selectedOptionId = pastChoice.selectedOptionId,
            onOptionConfirm = {},
            modifier = Modifier.padding(horizontal = SpacingTokens.s16)
        )
    }
}