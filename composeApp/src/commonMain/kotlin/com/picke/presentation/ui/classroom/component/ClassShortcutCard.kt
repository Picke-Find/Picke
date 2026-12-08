package com.picke.presentation.ui.classroom.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.img_class_my_desk
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

private object ClassShortcutCardDimens {
    val height = 118.dp
}

@Composable
fun ClassShortcutCard(
    title: String,
    description: String,
    image: DrawableResource,
    imageSize: Dp,
    imageEndOverflow: Dp,
    imageBottomOverflow: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(ClassShortcutCardDimens.height)
            .clip(RoundedCornerShape(RadiusTokens.default))
            .background(PickeTheme.colors.colorElementGrayDark)
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(image),
            contentDescription = null,
            modifier = Modifier
                .matchParentSize()
                .wrapContentSize(align = Alignment.BottomEnd, unbounded = true)
                .offset(x = imageEndOverflow, y = imageBottomOverflow)
                .requiredSize(imageSize),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SpacingTokens.s16),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4)
        ) {
            Text(
                text = title,
                color = PickeTheme.colors.colorTextInverse,
                style = PickeTheme.typography.bodyLgSemiBold
            )
            Text(
                text = description,
                color = PickeTheme.colors.colorTextMuted,
                style = PickeTheme.typography.bodyXsRegular
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ClassShortcutCardPreview() {
    PickeTheme {
        ClassShortcutCard(
            title = "내 클래스",
            description = "참여 중인 클래스",
            image = Res.drawable.img_class_my_desk,
            imageSize = 130.dp,
            imageEndOverflow = 7.dp,
            imageBottomOverflow = 50.dp,
            onClick = {},
            modifier = Modifier.fillMaxWidth()
        )
    }
}