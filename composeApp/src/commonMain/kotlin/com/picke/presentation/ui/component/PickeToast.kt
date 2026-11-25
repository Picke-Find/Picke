package com.picke.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private const val TOAST_DURATION_MILLIS = 2000L

val LocalPickeToastState = staticCompositionLocalOf { PickeToastState() }

@Stable
class PickeToastState {

    internal var currentToast by mutableStateOf<PickeToastData?>(null)
        private set

    private var lastToastId = 0

    fun show(message: String) {
        lastToastId++
        currentToast = PickeToastData(id = lastToastId, message = message)
    }

    internal fun dismiss() {
        currentToast = null
    }
}

internal data class PickeToastData(
    val id: Int,
    val message: String
)

@Composable
fun rememberPickeToastState(): PickeToastState = remember { PickeToastState() }

@Composable
fun PickeToastHost(
    toastState: PickeToastState,
    modifier: Modifier = Modifier
) {
    val currentToast = toastState.currentToast

    LaunchedEffect(currentToast) {
        if (currentToast != null) {
            delay(TOAST_DURATION_MILLIS.milliseconds)
            toastState.dismiss()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = SpacingTokens.s24)
            .padding(bottom = SpacingTokens.s64),
        contentAlignment = Alignment.BottomCenter
    ) {
        if (currentToast != null) {
            PickeToast(message = currentToast.message)
        }
    }
}

@Composable
private fun PickeToast(
    message: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = message,
        modifier = modifier
            .background(
                color = PickeTheme.colors.gray800,
                shape = RoundedCornerShape(RadiusTokens.max)
            )
            .padding(horizontal = SpacingTokens.s20, vertical = SpacingTokens.s12),
        color = PickeTheme.colors.textInverse,
        textAlign = TextAlign.Center,
        style = PickeTheme.typography.bodySmMedium
    )
}

@Preview(showBackground = true)
@Composable
private fun PickeToastPreview() {
    PickeTheme {
        PickeToast(message = "다시 시도해주세요.")
    }
}