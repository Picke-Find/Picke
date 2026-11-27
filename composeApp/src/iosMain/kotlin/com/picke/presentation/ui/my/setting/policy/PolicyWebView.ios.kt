package com.picke.presentation.ui.my.setting.policy

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ObjCSignatureOverride
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSError
import platform.Foundation.NSURL
import platform.Foundation.NSURLRequest
import platform.WebKit.WKNavigation
import platform.WebKit.WKNavigationAction
import platform.WebKit.WKNavigationActionPolicy
import platform.WebKit.WKNavigationDelegateProtocol
import platform.WebKit.WKWebView
import platform.WebKit.WKWebViewConfiguration
import platform.darwin.NSObject

private const val HTTPS_SCHEME = "https"

private class PolicyNavigationDelegate(
    private val allowedHost: String?,
    private val onLoadFinished: () -> Unit,
    private val onLoadFailed: () -> Unit
) : NSObject(), WKNavigationDelegateProtocol {

    override fun webView(
        webView: WKWebView,
        decidePolicyForNavigationAction: WKNavigationAction,
        decisionHandler: (WKNavigationActionPolicy) -> Unit
    ) {
        val target = decidePolicyForNavigationAction.request.URL
        if (target?.scheme == HTTPS_SCHEME && target.host == allowedHost) {
            decisionHandler(WKNavigationActionPolicy.WKNavigationActionPolicyAllow)
        } else {
            decisionHandler(WKNavigationActionPolicy.WKNavigationActionPolicyCancel)
        }
    }

    override fun webView(webView: WKWebView, didFinishNavigation: WKNavigation?) {
        onLoadFinished()
    }

    @ObjCSignatureOverride
    override fun webView(
        webView: WKWebView,
        didFailProvisionalNavigation: WKNavigation?,
        withError: NSError
    ) {
        onLoadFailed()
    }

    @ObjCSignatureOverride
    override fun webView(
        webView: WKWebView,
        didFailNavigation: WKNavigation?,
        withError: NSError
    ) {
        onLoadFailed()
    }
}

@Composable
actual fun PolicyWebView(
    url: String,
    onLoadFinished: () -> Unit,
    onLoadFailed: () -> Unit,
    modifier: Modifier
) {
    val currentOnLoadFinished by rememberUpdatedState(onLoadFinished)
    val currentOnLoadFailed by rememberUpdatedState(onLoadFailed)

    val navigationDelegate = remember(url) {
        PolicyNavigationDelegate(
            allowedHost = NSURL.URLWithString(url)?.host,
            onLoadFinished = { currentOnLoadFinished() },
            onLoadFailed = { currentOnLoadFailed() }
        )
    }

    UIKitView(
        factory = {
            val configuration = WKWebViewConfiguration()
            configuration.defaultWebpagePreferences.allowsContentJavaScript = false
            WKWebView(frame = CGRectMake(0.0, 0.0, 0.0, 0.0), configuration = configuration).apply {
                setNavigationDelegate(navigationDelegate)
                val nsUrl = NSURL.URLWithString(url)
                if (nsUrl != null) loadRequest(NSURLRequest.requestWithURL(nsUrl)) else currentOnLoadFailed()
            }
        },
        modifier = modifier
    )
}