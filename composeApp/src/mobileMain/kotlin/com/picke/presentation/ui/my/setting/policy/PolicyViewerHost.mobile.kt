package com.picke.presentation.ui.my.setting.policy

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.picke.presentation.ui.my.setting.policy.model.PolicyDocument

@Composable
actual fun PolicyViewerHost(content: @Composable (openPolicy: (PolicyDocument) -> Unit) -> Unit) {
    var openedDocument by rememberSaveable { mutableStateOf<PolicyDocument?>(null) }

    content { document -> openedDocument = document }

    openedDocument?.let { document ->
        Dialog(
            onDismissRequest = { openedDocument = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            PolicyWebViewScreen(
                titleRes = document.titleRes,
                url = document.url,
                onBackClick = { openedDocument = null }
            )
        }
    }
}