package com.picke.presentation.ui.classroom.classcreate.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateMethod
import com.picke.presentation.ui.classroom.classcreate.model.ClassMethodGuideUiModel
import com.picke.presentation.ui.classroom.classcreate.model.toGuideUiModel
import com.picke.presentation.ui.classroom.component.ClassBottomSheet
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.class_guide_confirm
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object ClassMethodGuideSheetDimens {
    val chatHeight = 154.dp
    val chatFadeHeight = 100.dp
    val bubbleWidth = 222.dp
}

@Composable
fun ClassMethodGuideSheet(
    method: ClassCreateMethod,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    ClassBottomSheet(
        onDismiss = onDismiss,
        modifier = modifier
    ) {
        ClassMethodGuideSheetContent(
            method = method,
            onConfirmClick = onDismiss
        )
    }
}

@Composable
private fun ClassMethodGuideSheetContent(
    method: ClassCreateMethod,
    onConfirmClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // TODO: 토큰 동기화 - color/surface/beige-subtle
    val boxColor = PickeTheme.colors.backgroundBeige

    val guide = method.toGuideUiModel()

    Column(
        modifier = modifier.padding(
            start = SpacingTokens.s16,
            end = SpacingTokens.s16,
            bottom = SpacingTokens.s24
        )
    ) {
        Text(
            text = stringResource(guide.titleRes),
            color = PickeTheme.colors.textDefault,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
            style = PickeTheme.typography.headingXl
        )

        Spacer(modifier = Modifier.height(SpacingTokens.s20))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = boxColor,
                    shape = RoundedCornerShape(RadiusTokens.default)
                )
                .padding(SpacingTokens.s16),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s20)
        ) {
            ClassMethodGuideChat(
                guide = guide,
                fadeColor = boxColor
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(guide.headlineRes),
                    color = PickeTheme.colors.textDefault,
                    textAlign = TextAlign.Center,
                    style = PickeTheme.typography.bodyLgBold
                )
                Text(
                    text = stringResource(guide.descriptionRes),
                    color = PickeTheme.colors.textBody,
                    textAlign = TextAlign.Center,
                    style = PickeTheme.typography.bodySmMedium
                )
            }
        }

        PickeButton(
            text = stringResource(Res.string.class_guide_confirm),
            onClick = onConfirmClick,
            modifier = Modifier.padding(top = SpacingTokens.s24)
        )
    }
}

@Composable
private fun ClassMethodGuideChat(
    guide: ClassMethodGuideUiModel,
    fadeColor: Color,
    modifier: Modifier = Modifier
) {
    val nameColor =
        if (guide.isUserReply) PickeTheme.colors.textDefault else PickeTheme.colors.textSubtler
    val rightBubbleColor =
        if (guide.isUserReply) PickeTheme.colors.surfaceBeigeStrong else PickeTheme.colors.beige500
    val rightBubbleBorderColor =
        if (guide.isUserReply) PickeTheme.colors.borderBeigeDefault else PickeTheme.colors.beige700

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(ClassMethodGuideSheetDimens.chatHeight)
            .clipToBounds()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(
                    align = Alignment.Top,
                    unbounded = true
                )
                .padding(horizontal = SpacingTokens.s16),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s16)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s4)) {
                Image(
                    painter = painterResource(guide.leftAvatarRes),
                    contentDescription = null
                )

                ClassMethodGuideChatBubble(
                    name = stringResource(guide.leftNameRes),
                    message = stringResource(guide.leftMessageRes),
                    nameColor = nameColor,
                    bubbleColor = PickeTheme.colors.surfaceBeigeDefault,
                    bubbleBorderColor = PickeTheme.colors.borderBeigeDefault,
                    horizontalAlignment = Alignment.Start
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    space = SpacingTokens.s4,
                    alignment = Alignment.End
                )
            ) {
                ClassMethodGuideChatBubble(
                    name = stringResource(guide.rightNameRes),
                    message = stringResource(guide.rightMessageRes),
                    nameColor = nameColor,
                    bubbleColor = rightBubbleColor,
                    bubbleBorderColor = rightBubbleBorderColor,
                    horizontalAlignment = Alignment.End
                )

                Image(
                    painter = painterResource(guide.rightAvatarRes),
                    contentDescription = null
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(ClassMethodGuideSheetDimens.chatFadeHeight)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            fadeColor.copy(alpha = 0f),
                            fadeColor
                        )
                    )
                )
        )
    }
}

@Composable
private fun ClassMethodGuideChatBubble(
    name: String,
    message: String,
    nameColor: Color,
    bubbleColor: Color,
    bubbleBorderColor: Color,
    horizontalAlignment: Alignment.Horizontal,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(RadiusTokens.default)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4),
        horizontalAlignment = horizontalAlignment
    ) {
        Text(
            text = name,
            color = nameColor,
            style = PickeTheme.typography.captionMdSemiBold
        )
        Text(
            text = message,
            modifier = Modifier
                .width(ClassMethodGuideSheetDimens.bubbleWidth)
                .background(
                    color = bubbleColor,
                    shape = shape
                )
                .border(
                    width = ComponentNumberTokens.borderWidthRegular,
                    color = bubbleBorderColor,
                    shape = shape
                )
                .padding(
                    horizontal = SpacingTokens.s6,
                    vertical = SpacingTokens.s4
                ),
            color = PickeTheme.colors.textBody,
            style = PickeTheme.typography.captionSmRegular
        )
    }
}

@Preview(name = "Pické 배틀", showBackground = true)
@Composable
private fun ClassMethodGuideSheetContentPreview() {
    PickeTheme {
        ClassMethodGuideSheetContent(
            method = ClassCreateMethod.CONTENT,
            onConfirmClick = {},
            modifier = Modifier.background(PickeTheme.colors.colorBackgroundWhite)
        )
    }
}

@Preview(name = "커스텀 배틀", showBackground = true)
@Composable
private fun ClassMethodGuideSheetCustomContentPreview() {
    PickeTheme {
        ClassMethodGuideSheetContent(
            method = ClassCreateMethod.AI_TOPIC,
            onConfirmClick = {},
            modifier = Modifier.background(PickeTheme.colors.colorBackgroundWhite)
        )
    }
}