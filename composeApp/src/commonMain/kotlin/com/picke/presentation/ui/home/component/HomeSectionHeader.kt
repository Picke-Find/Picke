package com.picke.presentation.ui.home.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens

@Composable
fun HomeSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    highlightText: String? = null
) {
    val highlightColor = PickeTheme.colors.primary500

    val annotatedTitle = buildAnnotatedString {
        if (highlightText != null && title.contains(highlightText)) {
            val startIndex = title.indexOf(highlightText)
            val endIndex = startIndex + highlightText.length
            append(title.substring(0, startIndex))
            withStyle(style = SpanStyle(color = highlightColor)) {
                append(highlightText)
            }
            append(title.substring(endIndex))
        } else {
            append(title)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = SpacingTokens.s12),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = annotatedTitle,
            color = PickeTheme.colors.textDefault,
            style = PickeTheme.typography.headingMd
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeSectionHeaderPreview() {
    PickeTheme {
        HomeSectionHeader(
            title = "지금 뜨는 배틀",
            highlightText = "배틀"
        )
    }
}