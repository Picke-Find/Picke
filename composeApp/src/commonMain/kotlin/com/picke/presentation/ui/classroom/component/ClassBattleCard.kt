package com.picke.presentation.ui.classroom.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.classroom.model.ClassBattleOptionUiModel
import com.picke.presentation.ui.classroom.model.ClassBattleUiModel
import com.picke.presentation.ui.component.PickeBadge
import com.picke.presentation.ui.component.ProfileImage
import com.picke.presentation.ui.component.ProfileImageKind
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.class_battle_duration
import com.picke.resources.class_battle_versus
import com.picke.resources.home_best_battle_tag
import com.picke.resources.ic_clock
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val OPTION_COUNT = 2

private object ClassBattleCardDimens {
    val versusSize = 24.dp
}

@Composable
fun ClassBattleCard(
    battle: ClassBattleUiModel,
    modifier: Modifier = Modifier,
    isSelected: Boolean? = null,
    onClick: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(RadiusTokens.default)
    val borderColor = if (isSelected == true) {
        PickeTheme.colors.borderPrimaryDefault
    } else {
        PickeTheme.colors.cardBaseBorderDefault
    }
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(PickeTheme.colors.cardBaseBackgroundDefault, shape)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = borderColor,
                shape = shape
            )
            .then(clickModifier)
            .padding(SpacingTokens.s12),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s16)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)) {
            ClassBattleCardHeader(
                battle = battle,
                isSelected = isSelected
            )

            Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4)) {
                Text(
                    text = battle.title,
                    color = PickeTheme.colors.cardBaseTextTitle,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                    style = PickeTheme.typography.headingXs
                )
                Text(
                    text = battle.description,
                    color = PickeTheme.colors.gray200,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                    style = PickeTheme.typography.bodyXxsMedium
                )
            }
        }

        if (battle.options.size == OPTION_COUNT) {
            ClassBattleOptionRow(
                options = battle.options,
                showsAvatar = !battle.isAiQuestion
            )
        }
    }
}

@Composable
private fun ClassBattleCardHeader(
    battle: ClassBattleUiModel,
    isSelected: Boolean?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (battle.tag != null) {
            PickeBadge(
                text = stringResource(Res.string.home_best_battle_tag, battle.tag),
                horizontalPadding = SpacingTokens.s4
            )
        }

        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(
                space = SpacingTokens.s6,
                alignment = Alignment.End
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (battle.durationMinutes != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s2),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_clock),
                        contentDescription = null,
                        modifier = Modifier.size(ComponentNumberTokens.iconSm),
                        tint = PickeTheme.colors.textMuted
                    )
                    Text(
                        text = stringResource(
                            Res.string.class_battle_duration,
                            battle.durationMinutes
                        ),
                        color = PickeTheme.colors.textMuted,
                        style = PickeTheme.typography.bodyXxsMedium
                    )
                }
            }

            if (isSelected != null) {
                ClassCheckbox(isChecked = isSelected)
            }
        }
    }
}

@Composable
private fun ClassBattleOptionRow(
    options: List<ClassBattleOptionUiModel>,
    showsAvatar: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ClassBattleOptionBox(
            option = options.first(),
            showsAvatar = showsAvatar,
            modifier = Modifier.weight(1f)
        )

        Box(
            modifier = Modifier
                .size(ClassBattleCardDimens.versusSize)
                .background(PickeTheme.colors.secondary200, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(Res.string.class_battle_versus),
                color = PickeTheme.colors.gray900,
                style = PickeTheme.typography.captionSmBold
            )
        }

        ClassBattleOptionBox(
            option = options.last(),
            showsAvatar = showsAvatar,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ClassBattleOptionBox(
    option: ClassBattleOptionUiModel,
    showsAvatar: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(RadiusTokens.default)

    Row(
        modifier = modifier
            .background(PickeTheme.colors.cardOpinionBackgroundDefault, shape)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.cardBaseBorderDefault,
                shape = shape
            )
            .padding(SpacingTokens.s8),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s4),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showsAvatar) {
            ProfileImage(
                imageUrl = option.imageUrl,
                size = ComponentNumberTokens.avatarMd,
                kind = ProfileImageKind.PHILOSOPHER
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s2)) {
            Text(
                text = option.title,
                color = PickeTheme.colors.cardBaseTextTitle,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                style = PickeTheme.typography.captionMdSemiBold
            )
            Text(
                text = option.representative,
                color = PickeTheme.colors.cardBaseTextDecription,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                style = PickeTheme.typography.captionSmRegular
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ClassBattleCardPreview() {
    val battle = DummyData.dummyClassBattles.first()

    PickeTheme {
        Column(
            modifier = Modifier.padding(SpacingTokens.s16),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s16)
        ) {
            ClassBattleCard(battle = battle)
            ClassBattleCard(battle = battle.copy(durationMinutes = null, isAiQuestion = true))
            ClassBattleCard(
                battle = battle,
                isSelected = true,
                onClick = {}
            )
            ClassBattleCard(
                battle = battle,
                isSelected = false,
                onClick = {}
            )
        }
    }
}