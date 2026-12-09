package com.picke.presentation.ui.classroom.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private const val VISIBLE_ALPHA = 1f
private const val HIDDEN_ALPHA = 0f

@Composable
fun ClassSettingErrorText(
    text: String,
    isVisible: Boolean,
    modifier: Modifier = Modifier
) {
    val visibilityModifier = if (isVisible) {
        Modifier.alpha(VISIBLE_ALPHA)
    } else {
        Modifier
            .alpha(HIDDEN_ALPHA)
            .clearAndSetSemantics {}
    }

    Text(
        text = text,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = SpacingTokens.s8)
            .then(visibilityModifier),
        color = PickeTheme.colors.textError,
        maxLines = 1,
        style = PickeTheme.typography.captionLgMedium
    )
}

@Preview(name = "오류", showBackground = true)
@Composable
private fun ClassSettingErrorTextPreview() {
    PickeTheme {
        ClassSettingErrorText(
            text = "공백만으로는 클래스를 만들 수 없어요",
            isVisible = true
        )
    }
}

@Preview(name = "오류 없음", showBackground = true)
@Composable
private fun ClassSettingErrorTextHiddenPreview() {
    PickeTheme {
        ClassSettingErrorText(
            text = "공백만으로는 클래스를 만들 수 없어요",
            isVisible = false
        )
    }
}