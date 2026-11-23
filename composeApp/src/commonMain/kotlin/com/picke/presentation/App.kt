package com.picke.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.rememberPretendardFontFamily

@Composable
fun App() {
    val fontFamily = rememberPretendardFontFamily()

    if (fontFamily != null) {
        PickeTheme(fontFamily = fontFamily) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PickeTheme.colors.surfaceBeigeDefault),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Picke",
                    color = PickeTheme.colors.primary500,
                    style = PickeTheme.typography.displayLg
                )
            }
        }
    }
}