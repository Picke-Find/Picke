package com.picke.presentation.ui.my.setting.policy

import androidx.compose.runtime.Composable
import com.picke.presentation.ui.my.setting.policy.model.PolicyDocument

@Composable
expect fun PolicyViewerHost(content: @Composable (openPolicy: (PolicyDocument) -> Unit) -> Unit)