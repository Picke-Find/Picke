package com.picke.presentation.ui.my.setting.policy

import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri

private const val HTTPS_SCHEME = "https"

@Composable
actual fun PolicyWebView(
    url: String,
    onLoadFinished: () -> Unit,
    onLoadFailed: () -> Unit,
    modifier: Modifier
) {
    val currentOnLoadFinished by rememberUpdatedState(onLoadFinished)
    val currentOnLoadFailed by rememberUpdatedState(onLoadFailed)

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = false
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView,
                        request: WebResourceRequest
                    ): Boolean {
                        val target = request.url
                        return target.scheme != HTTPS_SCHEME || target.host != url.toUri().host
                    }

                    override fun onPageFinished(view: WebView, url: String) {
                        currentOnLoadFinished()
                    }

                    override fun onReceivedError(
                        view: WebView,
                        request: WebResourceRequest,
                        error: WebResourceError
                    ) {
                        if (request.isForMainFrame) currentOnLoadFailed()
                    }
                }
                loadUrl(url)
            }
        },
        modifier = modifier,
        onRelease = { webView -> webView.destroy() }
    )
}