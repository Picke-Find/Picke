package com.picke.presentation.ui.login

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.uikit.LocalUIViewController
import com.picke.config.AppConfig
import com.picke.presentation.ui.login.model.Provider
import com.picke.presentation.ui.login.model.SocialLoginResult
import kotlinx.cinterop.ObjCAction
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSCharacterSet
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.NSURLRequest
import platform.Foundation.NSUUID
import platform.Foundation.create
import platform.Foundation.stringByAddingPercentEncodingWithAllowedCharacters
import platform.Foundation.stringByRemovingPercentEncoding
import platform.UIKit.UIBarButtonItem
import platform.UIKit.UIBarButtonSystemItem
import platform.UIKit.UIDevice
import platform.UIKit.UIModalPresentationFullScreen
import platform.UIKit.UINavigationController
import platform.UIKit.UIViewController
import platform.UIKit.navigationItem
import platform.WebKit.WKNavigationAction
import platform.WebKit.WKNavigationActionPolicy
import platform.WebKit.WKNavigationDelegateProtocol
import platform.WebKit.WKWebView
import platform.WebKit.WKWebViewConfiguration
import platform.WebKit.WKWebsiteDataStore
import platform.darwin.NSObject
import platform.objc.sel_registerName

private const val KAKAO_AUTHORIZE_URL = "https://kauth.kakao.com/oauth/authorize"
private const val KAKAO_REDIRECT_PATH = "oauth/kakao"
private const val GOOGLE_AUTHORIZE_URL = "https://accounts.google.com/o/oauth2/v2/auth"
private const val GOOGLE_REDIRECT_PATH = "oauth/google"
private const val GOOGLE_SCOPE = "email profile"
private const val PARAMETER_CODE = "code"
private const val PARAMETER_STATE = "state"
private const val PARAMETER_ERROR = "error"
private const val ERROR_ACCESS_DENIED = "access_denied"
private const val PROMPT_LOGIN = "login"
private const val PROMPT_SELECT_ACCOUNT = "select_account"
private const val ACCESS_TYPE_OFFLINE = "offline"
private const val CLOSE_ACTION = "close"

private class OAuthNavigationDelegate(
    private val redirectHost: String?,
    private val redirectPath: String?,
    private val onRedirect: (NSURL) -> Unit
) : NSObject(), WKNavigationDelegateProtocol {

    override fun webView(
        webView: WKWebView,
        decidePolicyForNavigationAction: WKNavigationAction,
        decisionHandler: (WKNavigationActionPolicy) -> Unit
    ) {
        val url = decidePolicyForNavigationAction.request.URL
        if (url != null && url.host == redirectHost && url.path == redirectPath) {
            decisionHandler(WKNavigationActionPolicy.WKNavigationActionPolicyCancel)
            onRedirect(url)
        } else {
            decisionHandler(WKNavigationActionPolicy.WKNavigationActionPolicyAllow)
        }
    }
}

private class CloseTarget(
    private val onClose: () -> Unit
) : NSObject() {

    @ObjCAction
    fun close() {
        onClose()
    }
}

private class IosSocialLoginLauncher(
    private val viewController: UIViewController,
    private val onResult: (SocialLoginResult) -> Unit
) : SocialLoginLauncher {

    private var navigationDelegate: OAuthNavigationDelegate? = null
    private var closeTarget: CloseTarget? = null

    override fun launch(provider: Provider) {
        when (provider) {
            Provider.KAKAO -> loginWithKakao()
            Provider.GOOGLE -> loginWithGoogle()
        }
    }

    private fun loginWithKakao() {
        val clientId = AppConfig.KAKAO_REST_API_KEY
        if (clientId.isEmpty() || AppConfig.API_BASE_URL.isEmpty()) {
            onResult(SocialLoginResult.Failure(Provider.KAKAO))
            return
        }

        val redirectUri = AppConfig.API_BASE_URL + KAKAO_REDIRECT_PATH
        val state = NSUUID().UUIDString
        val authorizeUrl = "$KAKAO_AUTHORIZE_URL?response_type=code" +
                "&client_id=${clientId.percentEncoded()}" +
                "&redirect_uri=${redirectUri.percentEncoded()}" +
                "&state=$state" +
                "&prompt=$PROMPT_LOGIN"

        presentWebView(
            provider = Provider.KAKAO,
            authorizeUrl = authorizeUrl,
            redirectUri = redirectUri,
            customUserAgent = null,
            isEphemeralSession = true
        ) { url ->
            onResult(redirectResult(Provider.KAKAO, url, state, redirectUri))
        }
    }

    private fun loginWithGoogle() {
        val clientId = AppConfig.GOOGLE_WEB_CLIENT_ID
        if (clientId.isEmpty() || AppConfig.API_BASE_URL.isEmpty()) {
            onResult(SocialLoginResult.Failure(Provider.GOOGLE))
            return
        }

        val redirectUri = AppConfig.API_BASE_URL + GOOGLE_REDIRECT_PATH
        val state = NSUUID().UUIDString
        val authorizeUrl = "$GOOGLE_AUTHORIZE_URL?response_type=code" +
                "&client_id=${clientId.percentEncoded()}" +
                "&redirect_uri=${redirectUri.percentEncoded()}" +
                "&scope=${GOOGLE_SCOPE.percentEncoded()}" +
                "&state=$state" +
                "&prompt=$PROMPT_SELECT_ACCOUNT" +
                "&access_type=$ACCESS_TYPE_OFFLINE"

        presentWebView(
            provider = Provider.GOOGLE,
            authorizeUrl = authorizeUrl,
            redirectUri = redirectUri,
            customUserAgent = mobileSafariUserAgent(),
            isEphemeralSession = false
        ) { url ->
            onResult(redirectResult(Provider.GOOGLE, url, state, redirectUri))
        }
    }

    private fun presentWebView(
        provider: Provider,
        authorizeUrl: String,
        redirectUri: String,
        customUserAgent: String?,
        isEphemeralSession: Boolean,
        onRedirect: (NSURL) -> Unit
    ) {
        val authorizeNsUrl = NSURL.URLWithString(authorizeUrl)
        val redirectNsUrl = NSURL.URLWithString(redirectUri)
        if (authorizeNsUrl == null || redirectNsUrl == null) {
            onResult(SocialLoginResult.Failure(provider))
            return
        }

        val configuration = WKWebViewConfiguration()
        if (isEphemeralSession) {
            configuration.websiteDataStore = WKWebsiteDataStore.nonPersistentDataStore()
        }
        val webView =
            WKWebView(frame = CGRectMake(0.0, 0.0, 0.0, 0.0), configuration = configuration)
        webView.customUserAgent = customUserAgent
        val webViewController = UIViewController()
        webViewController.setView(webView)
        val navigationController = UINavigationController(rootViewController = webViewController)
        navigationController.modalPresentationStyle = UIModalPresentationFullScreen

        val delegate = OAuthNavigationDelegate(
            redirectHost = redirectNsUrl.host,
            redirectPath = redirectNsUrl.path
        ) { url ->
            close(navigationController)
            onRedirect(url)
        }
        val target = CloseTarget {
            close(navigationController)
            onResult(SocialLoginResult.Cancelled)
        }
        navigationDelegate = delegate
        closeTarget = target
        webView.navigationDelegate = delegate
        webViewController.navigationItem.leftBarButtonItem = UIBarButtonItem(
            barButtonSystemItem = UIBarButtonSystemItem.UIBarButtonSystemItemClose,
            target = target,
            action = sel_registerName(CLOSE_ACTION)
        )

        webView.loadRequest(NSURLRequest.requestWithURL(authorizeNsUrl))
        viewController.presentViewController(
            navigationController,
            animated = true,
            completion = null
        )
    }

    private fun close(navigationController: UINavigationController) {
        navigationController.dismissViewControllerAnimated(true, completion = null)
        navigationDelegate = null
        closeTarget = null
    }

    private fun redirectResult(
        provider: Provider,
        url: NSURL,
        state: String,
        redirectUri: String
    ): SocialLoginResult {
        val authCode = url.queryParameter(PARAMETER_CODE)
        return when {
            url.queryParameter(PARAMETER_ERROR) == ERROR_ACCESS_DENIED -> {
                SocialLoginResult.Cancelled
            }

            authCode.isEmpty() || url.queryParameter(PARAMETER_STATE) != state -> {
                SocialLoginResult.Failure(provider)
            }

            else -> {
                SocialLoginResult.Success(
                    provider = provider,
                    authCode = authCode,
                    redirectUri = redirectUri
                )
            }
        }
    }

    private fun mobileSafariUserAgent(): String {
        val systemVersion = UIDevice.currentDevice.systemVersion
        val osVersion = systemVersion.replace('.', '_')
        return "Mozilla/5.0 (iPhone; CPU iPhone OS $osVersion like Mac OS X) " +
                "AppleWebKit/605.1.15 (KHTML, like Gecko) Version/$systemVersion Mobile/15E148 Safari/604.1"
    }

    private fun String.percentEncoded(): String =
        NSString.create(string = this).stringByAddingPercentEncodingWithAllowedCharacters(
            NSCharacterSet.alphanumericCharacterSet
        ) ?: this

    private fun NSURL.queryParameter(name: String): String {
        val value = (query ?: "").split("&").firstNotNullOfOrNull { pair ->
            if (pair.substringBefore("=") == name) pair.substringAfter("=", "") else null
        } ?: return ""
        return NSString.create(string = value).stringByRemovingPercentEncoding ?: value
    }
}

@Composable
actual fun rememberSocialLoginLauncher(onResult: (SocialLoginResult) -> Unit): SocialLoginLauncher {
    val viewController = LocalUIViewController.current

    val currentOnResult by rememberUpdatedState(onResult)

    return remember(viewController) {
        IosSocialLoginLauncher(viewController) { result ->
            currentOnResult(result)
        }
    }
}