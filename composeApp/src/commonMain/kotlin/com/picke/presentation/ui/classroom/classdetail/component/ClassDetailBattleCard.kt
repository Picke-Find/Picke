package com.picke.presentation.ui.classroom.classdetail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.picke.presentation.ui.classroom.model.ClassBattleUiModel
import com.picke.presentation.ui.component.PickeBadge
import com.picke.presentation.ui.component.PickeBadgeColor
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.class_battle_duration
import com.picke.resources.home_best_battle_tag
import com.picke.resources.ic_clock
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object ClassDetailBattleCardDimens {
    val thumbnailWidth = 76.dp
    val thumbnailHeight = 105.dp
}

private const val DESCRIPTION_MAX_LINES = 2

@Composable
fun ClassDetailBattleCard(
    battle: ClassBattleUiModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(PickeTheme.colors.colorSurfaceWhite)
    ) {
        HorizontalDivider(
            thickness = ComponentNumberTokens.borderWidthRegular,
            color = PickeTheme.colors.colorBorderBeige
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SpacingTokens.s16, vertical = SpacingTokens.s12),
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
        ) {
            AsyncImage(
                model = battle.thumbnailUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(
                        width = ClassDetailBattleCardDimens.thumbnailWidth,
                        height = ClassDetailBattleCardDimens.thumbnailHeight
                    )
                    .clip(RoundedCornerShape(RadiusTokens.default))
                    .background(PickeTheme.colors.colorElementBeige),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = ClassDetailBattleCardDimens.thumbnailHeight),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s6),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (battle.tag != null) {
                            PickeBadge(
                                text = stringResource(Res.string.home_best_battle_tag, battle.tag),
                                color = PickeBadgeColor.PRIMARY,
                                horizontalPadding = SpacingTokens.s4
                            )
                        }

                        Text(
                            text = battle.title,
                            modifier = Modifier.weight(1f),
                            color = PickeTheme.colors.colorTextBasic,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1,
                            style = PickeTheme.typography.bodySmSemiBold
                        )
                    }

                    Text(
                        text = battle.description,
                        modifier = Modifier.padding(horizontal = SpacingTokens.s2),
                        color = PickeTheme.colors.colorTextMuted,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = DESCRIPTION_MAX_LINES,
                        style = PickeTheme.typography.bodyXsRegular
                    )
                }

                if (battle.durationMinutes != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(
                            space = SpacingTokens.s2,
                            alignment = Alignment.End
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_clock),
                            contentDescription = null,
                            modifier = Modifier.size(ComponentNumberTokens.iconSm),
                            tint = PickeTheme.colors.colorTextMuted
                        )
                        Text(
                            text = stringResource(
                                Res.string.class_battle_duration,
                                battle.durationMinutes
                            ),
                            color = PickeTheme.colors.colorTextMuted,
                            style = PickeTheme.typography.captionLgMedium
                        )
                    }
                }
            }
        }

        HorizontalDivider(
            thickness = ComponentNumberTokens.borderWidthRegular,
            color = PickeTheme.colors.colorBorderBeige
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ClassDetailBattleCardPreview() {
    PickeTheme {
        ClassDetailBattleCard(battle = DummyData.dummyClassBattles.first())
    }
}