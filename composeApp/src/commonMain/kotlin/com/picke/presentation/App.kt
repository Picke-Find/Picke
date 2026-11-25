package com.picke.presentation

import androidx.compose.runtime.Composable
import com.picke.di.appModules
import com.picke.presentation.ui.scenario.ScenarioScreen
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.rememberPretendardFontFamily
import org.koin.compose.KoinApplication
import org.koin.dsl.koinConfiguration

@Composable
fun App() {
    KoinApplication(koinConfiguration { modules(appModules()) }) {
        val fontFamily = rememberPretendardFontFamily()

        if (fontFamily != null) {
            PickeTheme(fontFamily = fontFamily) {
                ScenarioScreen()
            }
        }
    }
}