package com.picke.presentation.ui.my.setting.policy

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.resources.Res
import com.picke.resources.policy_load_error
import com.picke.resources.policy_title_privacy
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun PolicyWebViewScreen(
    titleRes: StringResource,
    url: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PickeTheme.colors.backgroundBeige)
            .statusBarsPadding()
    ) {
        PickeTopAppBar(
            backgroundColor = PickeTheme.colors.backgroundBeige,
            title = PickeTopAppBarTitle.Center(stringResource(titleRes)),
            onBackClick = onBackClick
        )

        PolicyWebViewContent(
            url = url,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )
    }
}

@Composable
private fun PolicyWebViewContent(
    url: String,
    modifier: Modifier = Modifier
) {
    var isLoading by remember(url) { mutableStateOf(true) }
    var isError by remember(url) { mutableStateOf(false) }

    Box(
        modifier = modifier.background(PickeTheme.colors.surfaceBeigeDefault),
        contentAlignment = Alignment.Center
    ) {
        if (!LocalInspectionMode.current) {
            PolicyWebView(
                url = url,
                onLoadFinished = { isLoading = false },
                onLoadFailed = {
                    isError = true
                    isLoading = false
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        if (isError) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PickeTheme.colors.surfaceBeigeDefault),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(Res.string.policy_load_error),
                    color = PickeTheme.colors.textMuted,
                    textAlign = TextAlign.Center,
                    style = PickeTheme.typography.bodySmRegular
                )
            }
        } else if (isLoading) {
            CircularProgressIndicator(color = PickeTheme.colors.primary900)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PolicyWebViewScreenPreview() {
    PickeTheme {
        PolicyWebViewScreen(
            titleRes = Res.string.policy_title_privacy,
            url = "https://example.com",
            onBackClick = {}
        )
    }
}