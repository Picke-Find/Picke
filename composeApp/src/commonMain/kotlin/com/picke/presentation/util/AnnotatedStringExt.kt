package com.picke.presentation.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.withStyle

fun AnnotatedString.Builder.appendHighlighted(text: String, highlight: String, style: SpanStyle) {
    val start = text.indexOf(highlight)
    if (start < 0) {
        append(text)
        return
    }
    val end = start + highlight.length
    append(text.take(start))
    withStyle(style) { append(highlight) }
    append(text.drop(end))
}