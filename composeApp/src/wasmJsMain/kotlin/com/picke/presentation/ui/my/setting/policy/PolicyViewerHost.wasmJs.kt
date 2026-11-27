package com.picke.presentation.ui.my.setting.policy

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
import com.picke.presentation.ui.my.setting.policy.model.PolicyDocument

@Composable
actual fun PolicyViewerHost(content: @Composable (openPolicy: (PolicyDocument) -> Unit) -> Unit) {
    val uriHandler = LocalUriHandler.current

    content { document -> uriHandler.openUri(document.url) }
}