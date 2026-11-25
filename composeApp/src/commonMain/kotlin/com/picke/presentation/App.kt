package com.picke.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import com.picke.di.appModules
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeToastHost
import com.picke.presentation.ui.component.rememberPickeToastState
import com.picke.presentation.ui.scenario.ScenarioScreen
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.rememberPretendardFontFamily
import org.koin.compose.KoinApplication
import org.koin.dsl.koinConfiguration

@Composable
fun App() {
    KoinApplication(koinConfiguration { modules(appModules()) }) {
        val fontFamily = rememberPretendardFontFamily()
        val toastState = rememberPickeToastState()

        if (fontFamily != null) {
            PickeTheme(fontFamily = fontFamily) {
                CompositionLocalProvider(LocalPickeToastState provides toastState) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ScenarioScreen()
                        PickeToastHost(toastState = toastState)
                    }
                }
            }
        }
    }
}