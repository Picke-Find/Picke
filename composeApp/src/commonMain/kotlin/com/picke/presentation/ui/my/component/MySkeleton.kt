package com.picke.presentation.ui.my.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.component.PickeSkeletonLine
import com.picke.presentation.ui.component.shimmer
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private object MySkeletonDimens {
    val profileImageSize = 52.dp
    val nicknameWidth = 100.dp
    val nicknameHeight = 20.dp
    val userTagWidth = 60.dp
    val userTagHeight = 14.dp
    val creditCardHeight = 64.dp
    val philosopherLabelWidth = 60.dp
    val philosopherLabelHeight = 14.dp
    val philosopherNameWidth = 100.dp
    val philosopherNameHeight = 18.dp
    val menuTitleWidth = 120.dp
    val menuTitleHeight = 18.dp
}

private const val SKELETON_MENU_COUNT = 4

@Composable
fun MySkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = SpacingTokens.s16)
    ) {
        ProfileInfoSkeleton()

        Spacer(modifier = Modifier.height(SpacingTokens.s16))
        CreditCardSkeleton()

        Spacer(modifier = Modifier.height(SpacingTokens.s16))
        PhilosopherTypeCardSkeleton()

        Spacer(modifier = Modifier.height(SpacingTokens.s16))
        repeat(SKELETON_MENU_COUNT) {
            MyPageMenuItemSkeleton()
        }
    }
}

@Composable
private fun ProfileInfoSkeleton(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(
            modifier = Modifier
                .size(MySkeletonDimens.profileImageSize)
                .clip(CircleShape)
                .shimmer()
        )

        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s2)) {
            PickeSkeletonLine(
                width = MySkeletonDimens.nicknameWidth,
                height = MySkeletonDimens.nicknameHeight
            )
            PickeSkeletonLine(
                width = MySkeletonDimens.userTagWidth,
                height = MySkeletonDimens.userTagHeight
            )
        }
    }
}

@Composable
private fun CreditCardSkeleton(modifier: Modifier = Modifier) {
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(MySkeletonDimens.creditCardHeight)
            .clip(RoundedCornerShape(RadiusTokens.default))
            .shimmer()
    )
}

@Composable
private fun PhilosopherTypeCardSkeleton(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(RadiusTokens.default)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PickeTheme.colors.surfaceBeigeStrong)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.borderBeigeDefault,
                shape = shape
            )
            .padding(SpacingTokens.s16),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(
            modifier = Modifier
                .size(ComponentNumberTokens.avatarMd)
                .clip(CircleShape)
                .shimmer()
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4)
        ) {
            PickeSkeletonLine(
                width = MySkeletonDimens.philosopherLabelWidth,
                height = MySkeletonDimens.philosopherLabelHeight
            )
            PickeSkeletonLine(
                width = MySkeletonDimens.philosopherNameWidth,
                height = MySkeletonDimens.philosopherNameHeight
            )
        }
    }
}

@Composable
private fun MyPageMenuItemSkeleton(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        PickeSkeletonLine(
            width = MySkeletonDimens.menuTitleWidth,
            height = MySkeletonDimens.menuTitleHeight,
            modifier = Modifier.padding(vertical = SpacingTokens.s20)
        )

        HorizontalDivider(
            thickness = ComponentNumberTokens.borderWidthRegular,
            color = PickeTheme.colors.colorBorderBeigeDark
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MySkeletonPreview() {
    PickeTheme {
        MySkeleton()
    }
}