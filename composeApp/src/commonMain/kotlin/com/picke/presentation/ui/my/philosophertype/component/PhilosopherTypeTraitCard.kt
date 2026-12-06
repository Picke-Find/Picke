package com.picke.presentation.ui.my.philosophertype.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTrait
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTraitUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.philosopher_type_trait_change
import com.picke.resources.philosopher_type_trait_ideal
import com.picke.resources.philosopher_type_trait_individual
import com.picke.resources.philosopher_type_trait_inner
import com.picke.resources.philosopher_type_trait_locked_message
import com.picke.resources.philosopher_type_trait_principle
import com.picke.resources.philosopher_type_trait_reason
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private object PhilosopherTypeTraitCardDimens {
    val chartHeight = 172.dp
    val chartRadius = 68.dp
    val chartLabelGap = 14.dp
    val chartGridStrokeWidth = 1.dp
    val chartDataStrokeWidth = 2.dp
    val chartDotRadius = 3.dp
    val lockedChartBlur = 2.5.dp
    val scoreBarWidth = 48.dp
    val scoreBarHeight = 4.dp
    val scoreBarCornerRadius = 1.dp
}

private const val MAX_SCORE = 100f
private const val CHART_GRID_LEVELS = 4
private const val CHART_DATA_FILL_ALPHA = 0.08f
private const val LOCKED_CHART_ALPHA = 0.4f
private const val SCORE_GRID_COLUMNS = 2
private const val FULL_CIRCLE = 2 * PI
private const val START_ANGLE = -PI / 2

private val lockedPlaceholderScores = listOf(92, 85, 45, 45, 88, 72)

@Composable
fun PhilosopherTypeTraitCard(
    traits: List<PhilosopherTraitUiModel>?,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(RadiusTokens.default)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PickeTheme.colors.colorSurfaceWhite)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.colorBorderBeige,
                shape = shape
            )
            .padding(horizontal = SpacingTokens.s20, vertical = SpacingTokens.s16),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
    ) {
        if (traits == null) {
            LockedTraitChart()
        } else {
            TraitRadarChart(
                traits = traits,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(PhilosopherTypeTraitCardDimens.chartHeight)
            )

            TraitScoreGrid(traits = traits)
        }
    }
}

@Composable
private fun LockedTraitChart(modifier: Modifier = Modifier) {
    val placeholderTraits = PhilosopherTrait.entries.zip(lockedPlaceholderScores) { trait, score ->
        PhilosopherTraitUiModel(trait = trait, score = score)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(PhilosopherTypeTraitCardDimens.chartHeight),
        contentAlignment = Alignment.Center
    ) {
        TraitRadarChart(
            traits = placeholderTraits,
            modifier = Modifier
                .fillMaxSize()
                .blur(PhilosopherTypeTraitCardDimens.lockedChartBlur)
                .alpha(LOCKED_CHART_ALPHA)
        )

        Text(
            text = stringResource(Res.string.philosopher_type_trait_locked_message),
            color = PickeTheme.colors.colorTextBasic,
            textAlign = TextAlign.Center,
            style = PickeTheme.typography.bodySmSemiBold
        )
    }
}

@Composable
private fun TraitRadarChart(
    traits: List<PhilosopherTraitUiModel>,
    modifier: Modifier = Modifier
) {
    val gridColor = PickeTheme.colors.colorBorderBeige
    val dataColor = PickeTheme.colors.colorBorderPrimary
    val labelColor = PickeTheme.colors.textSubtler
    val labelStyle = PickeTheme.typography.captionSmSemiBold

    val labels = traits.map { stringResource(it.trait.labelRes()) }

    val textMeasurer = rememberTextMeasurer()

    val scoreRatios = traits.map { it.score / MAX_SCORE }
    val dataFillColor = dataColor.copy(alpha = CHART_DATA_FILL_ALPHA)

    Canvas(modifier = modifier) {
        val radius = PhilosopherTypeTraitCardDimens.chartRadius.toPx()
        val labelRadius = radius + PhilosopherTypeTraitCardDimens.chartLabelGap.toPx()
        val vertexCount = traits.size

        for (level in 1..CHART_GRID_LEVELS) {
            val levelRatio = level.toFloat() / CHART_GRID_LEVELS
            val levelRatios = List(vertexCount) { levelRatio }
            drawPath(
                path = radarPath(radius = radius, ratios = levelRatios),
                color = gridColor,
                style = Stroke(width = PhilosopherTypeTraitCardDimens.chartGridStrokeWidth.toPx())
            )
        }

        val dataPath = radarPath(radius = radius, ratios = scoreRatios)
        drawPath(path = dataPath, color = dataFillColor)
        drawPath(
            path = dataPath,
            color = dataColor,
            style = Stroke(width = PhilosopherTypeTraitCardDimens.chartDataStrokeWidth.toPx())
        )

        scoreRatios.forEachIndexed { index, ratio ->
            val pointRadius = radius * ratio
            drawCircle(
                color = dataColor,
                radius = PhilosopherTypeTraitCardDimens.chartDotRadius.toPx(),
                center = radarVertex(index = index, count = vertexCount, radius = pointRadius)
            )
        }

        labels.forEachIndexed { index, label ->
            drawRadarLabel(
                label = label,
                labelCenter = radarVertex(index = index, count = vertexCount, radius = labelRadius),
                textMeasurer = textMeasurer,
                style = labelStyle,
                color = labelColor
            )
        }
    }
}

@Composable
private fun TraitScoreGrid(
    traits: List<PhilosopherTraitUiModel>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
    ) {
        traits.chunked(SCORE_GRID_COLUMNS).forEach { rowTraits ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
            ) {
                rowTraits.forEach { trait ->
                    TraitScoreItem(
                        trait = trait,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun TraitScoreItem(
    trait: PhilosopherTraitUiModel,
    modifier: Modifier = Modifier
) {
    val barShape = RoundedCornerShape(PhilosopherTypeTraitCardDimens.scoreBarCornerRadius)
    val scoreRatio = trait.score / MAX_SCORE

    Row(
        modifier = modifier
            .background(PickeTheme.colors.colorSurfaceBeigeDark)
            .padding(horizontal = SpacingTokens.s12, vertical = SpacingTokens.s8),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(trait.trait.labelRes()),
            color = PickeTheme.colors.textSubtler,
            style = PickeTheme.typography.captionSmMedium
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s6),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(
                        width = PhilosopherTypeTraitCardDimens.scoreBarWidth,
                        height = PhilosopherTypeTraitCardDimens.scoreBarHeight
                    )
                    .clip(barShape)
                    .background(PickeTheme.colors.colorSurfaceWhite)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(scoreRatio)
                        .height(PhilosopherTypeTraitCardDimens.scoreBarHeight)
                        .background(PickeTheme.colors.colorBorderPrimary)
                )
            }

            Text(
                text = trait.score.toString(),
                color = PickeTheme.colors.textSubtler,
                style = PickeTheme.typography.captionMdRegular
            )
        }
    }
}

private fun DrawScope.radarVertex(index: Int, count: Int, radius: Float): Offset {
    val angle = START_ANGLE + FULL_CIRCLE * index / count
    val x = center.x + radius * cos(angle).toFloat()
    val y = center.y + radius * sin(angle).toFloat()
    return Offset(x = x, y = y)
}

private fun DrawScope.radarPath(radius: Float, ratios: List<Float>): Path {
    val path = Path()
    ratios.forEachIndexed { index, ratio ->
        val vertexRadius = radius * ratio
        val vertex = radarVertex(index = index, count = ratios.size, radius = vertexRadius)
        if (index == 0) path.moveTo(vertex.x, vertex.y) else path.lineTo(vertex.x, vertex.y)
    }
    path.close()
    return path
}

private fun DrawScope.drawRadarLabel(
    label: String,
    labelCenter: Offset,
    textMeasurer: TextMeasurer,
    style: TextStyle,
    color: Color
) {
    val layoutResult = textMeasurer.measure(text = label, style = style)
    val halfWidth = layoutResult.size.width / 2f
    val halfHeight = layoutResult.size.height / 2f
    val topLeft = Offset(x = labelCenter.x - halfWidth, y = labelCenter.y - halfHeight)
    drawText(textLayoutResult = layoutResult, color = color, topLeft = topLeft)
}

private fun PhilosopherTrait.labelRes(): StringResource = when (this) {
    PhilosopherTrait.PRINCIPLE -> Res.string.philosopher_type_trait_principle
    PhilosopherTrait.REASON -> Res.string.philosopher_type_trait_reason
    PhilosopherTrait.INDIVIDUAL -> Res.string.philosopher_type_trait_individual
    PhilosopherTrait.CHANGE -> Res.string.philosopher_type_trait_change
    PhilosopherTrait.INNER -> Res.string.philosopher_type_trait_inner
    PhilosopherTrait.IDEAL -> Res.string.philosopher_type_trait_ideal
}

@Preview(showBackground = true)
@Composable
private fun PhilosopherTypeTraitCardPreview() {
    PickeTheme {
        Column(
            modifier = Modifier.padding(SpacingTokens.s16),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s16)
        ) {
            PhilosopherTypeTraitCard(traits = DummyData.dummyPhilosopherType.traits)
            PhilosopherTypeTraitCard(traits = null)
        }
    }
}