package com.picke.presentation.ui.my.setting.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.theme.PickeTheme

@Composable
fun SettingLoadingOverlay(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(interactionSource = null, indication = null) {},
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = PickeTheme.colors.primary900)
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingLoadingOverlayPreview() {
    PickeTheme {
        SettingLoadingOverlay()
    }
}