package com.picke.presentation

import androidx.compose.runtime.Composable
import com.picke.presentation.ui.scenario.ScenarioScreen
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.rememberPretendardFontFamily

@Composable
fun App() {
    val fontFamily = rememberPretendardFontFamily()

    if (fontFamily != null) {
        PickeTheme(fontFamily = fontFamily) {
            ScenarioScreen()
        }
    }
}