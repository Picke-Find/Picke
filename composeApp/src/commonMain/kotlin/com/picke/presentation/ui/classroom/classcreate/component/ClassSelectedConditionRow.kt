package com.picke.presentation.ui.classroom.classcreate.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.component.PickeBadge
import com.picke.presentation.ui.component.PickeBadgeColor
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.class_create_edit_condition
import com.picke.resources.class_create_selected_condition
import com.picke.resources.ic_reset
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val FADE_SOLID_STOP = 0.5f

private object ClassSelectedConditionRowDimens {
    val fadeWidth = 60.dp
    val fadeHeight = 32.dp
    val editButtonSize = 36.dp
}

@Composable
fun ClassSelectedConditionRow(
    conditions: List<String>,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fadeColor = PickeTheme.colors.backgroundBeige

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s12),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.class_create_selected_condition),
                color = PickeTheme.colors.textMuted,
                style = PickeTheme.typography.bodyXsMedium
            )
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s6)
                ) {
                    conditions.forEach { condition ->
                        PickeBadge(
                            text = condition,
                            color = PickeBadgeColor.PRIMARY,
                            horizontalPadding = SpacingTokens.s4
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(ClassSelectedConditionRowDimens.fadeWidth)
                        .height(ClassSelectedConditionRowDimens.fadeHeight)
                        .background(
                            Brush.horizontalGradient(
                                0f to fadeColor.copy(alpha = 0f),
                                FADE_SOLID_STOP to fadeColor
                            )
                        )
                )
            }
        }

        Box(
            modifier = Modifier
                .size(ClassSelectedConditionRowDimens.editButtonSize)
                .clip(CircleShape)
                .background(PickeTheme.colors.cardBaseBackgroundDefault)
                .border(
                    width = ComponentNumberTokens.borderWidthRegular,
                    color = PickeTheme.colors.primary100,
                    shape = CircleShape
                )
                .clickable(onClick = onEditClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_reset),
                contentDescription = stringResource(Res.string.class_create_edit_condition),
                modifier = Modifier.size(ComponentNumberTokens.iconMd),
                tint = PickeTheme.colors.textPrimary
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ClassSelectedConditionRowPreview() {
    PickeTheme {
        ClassSelectedConditionRow(
            conditions = listOf("트롤리 딜레마", "중급", "철학", "사회", "과학"),
            onEditClick = {},
            modifier = Modifier.padding(SpacingTokens.s16)
        )
    }
}