package com.picke.presentation.ui.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme

private object ShimmerDimens {
    val skeletonLineCornerRadius = 4.dp
    val previewLineWidth = 120.dp
    val previewLineHeight = 16.dp
}

private const val SHIMMER_DURATION_MILLIS = 1200
private const val SHIMMER_TRAVEL_RATIO = 2f

fun Modifier.shimmer(
    baseColor: Color? = null,
    highlightColor: Color? = null
): Modifier = composed {
    var size by remember { mutableStateOf(IntSize.Zero) }
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = -SHIMMER_TRAVEL_RATIO * size.width,
        targetValue = SHIMMER_TRAVEL_RATIO * size.width,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = SHIMMER_DURATION_MILLIS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerTranslate"
    )
    val resolvedBase = baseColor ?: PickeTheme.colors.surfaceBeigeStrong
    val resolvedHighlight = highlightColor ?: PickeTheme.colors.surfaceBeigeDefault

    this
        .background(
            brush = Brush.linearGradient(
                colors = listOf(resolvedBase, resolvedHighlight, resolvedBase),
                start = Offset(translateAnim, 0f),
                end = Offset(translateAnim + size.width, size.height.toFloat())
            )
        )
        .onGloballyPositioned { size = it.size }
}

@Composable
fun PickeSkeletonLine(
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
    baseColor: Color? = null,
    highlightColor: Color? = null
) {
    Spacer(
        modifier = modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(ShimmerDimens.skeletonLineCornerRadius))
            .shimmer(baseColor = baseColor, highlightColor = highlightColor)
    )
}

@Preview(showBackground = true)
@Composable
private fun SkeletonPreview() {
    PickeTheme {
        PickeSkeletonLine(
            width = ShimmerDimens.previewLineWidth,
            height = ShimmerDimens.previewLineHeight
        )
    }
}