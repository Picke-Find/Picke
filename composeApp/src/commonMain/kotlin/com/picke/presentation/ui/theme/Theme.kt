package com.picke.presentation.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.picke.presentation.ui.theme.tokens.BrandColorTokens
import com.picke.presentation.ui.theme.tokens.SemanticColorTokens

private val LightColorScheme = lightColorScheme(
    primary = BrandColorTokens.primary500,
    background = SemanticColorTokens.surfaceBeigeDefault,
    surface = Color.White
)

@Composable
fun PickeTheme(
    fontFamily: FontFamily = rememberPretendardFontFamily() ?: FontFamily.Default,
    content: @Composable () -> Unit
) {
    val typography = remember(fontFamily) { pickeTypography(fontFamily) }

    CompositionLocalProvider(
        LocalPickeTypography provides typography,
        LocalPickeColors provides PickeColors()
    ) {
        MaterialTheme(
            colorScheme = LightColorScheme,
            content = content
        )
    }
}

object PickeTheme {
    val colors: PickeColors
        @Composable
        get() = LocalPickeColors.current

    val typography: PickeTypography
        @Composable
        get() = LocalPickeTypography.current
}