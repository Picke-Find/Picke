package com.picke.presentation.ui.login

import android.accounts.Account
import android.app.Activity
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.gms.auth.api.identity.AuthorizationClient
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.Scopes
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Scope
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.kakao.sdk.auth.AuthCodeClient
import com.kakao.sdk.auth.model.Prompt
import com.kakao.sdk.common.model.ClientError
import com.kakao.sdk.common.model.ClientErrorCause
import com.picke.config.AppConfig
import com.picke.presentation.ui.login.model.Provider
import com.picke.presentation.ui.login.model.SocialLoginResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

private const val GOOGLE_ACCOUNT_TYPE = "com.google"

private val GOOGLE_SCOPES = listOf(
    Scope(Scopes.EMAIL),
    Scope(Scopes.PROFILE),
    Scope(Scopes.OPEN_ID)
)

private class AndroidSocialLoginLauncher(
    private val context: Context,
    private val coroutineScope: CoroutineScope,
    private val credentialManager: CredentialManager,
    private val authorizationClient: AuthorizationClient,
    private val authorizationLauncher: ActivityResultLauncher<IntentSenderRequest>,
    private val onResult: (SocialLoginResult) -> Unit
) : SocialLoginLauncher {

    override fun launch(provider: Provider) {
        when (provider) {
            Provider.KAKAO -> loginWithKakao()
            Provider.GOOGLE -> loginWithGoogle()
        }
    }

    private fun loginWithKakao() {
        if (AppConfig.KAKAO_DEBUG_APPKEY.isEmpty()) {
            onResult(SocialLoginResult.Failure(Provider.KAKAO))
            return
        }

        if (AuthCodeClient.instance.isKakaoTalkLoginAvailable(context)) {
            AuthCodeClient.instance.authorizeWithKakaoTalk(context) { authCode, error ->
                when {
                    error.isCancelled() -> onResult(SocialLoginResult.Cancelled)
                    error != null -> loginWithKakaoAccount()
                    else -> onResult(kakaoResult(authCode))
                }
            }
        } else {
            loginWithKakaoAccount()
        }
    }

    private fun loginWithKakaoAccount() {
        AuthCodeClient.instance.authorizeWithKakaoAccount(
            context = context,
            prompts = listOf(Prompt.LOGIN)
        ) { authCode, error ->
            when {
                error.isCancelled() -> onResult(SocialLoginResult.Cancelled)
                error != null -> onResult(SocialLoginResult.Failure(Provider.KAKAO))
                else -> onResult(kakaoResult(authCode))
            }
        }
    }

    private fun loginWithGoogle() {
        if (AppConfig.GOOGLE_WEB_CLIENT_ID.isEmpty()) {
            onResult(SocialLoginResult.Failure(Provider.GOOGLE))
            return
        }

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(
                GetSignInWithGoogleOption.Builder(AppConfig.GOOGLE_WEB_CLIENT_ID).build()
            )
            .build()

        coroutineScope.launch {
            try {
                val credential = credentialManager.getCredential(context, request).credential
                val email = if (credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    GoogleIdTokenCredential.createFrom(credential.data).email
                } else {
                    null
                }
                if (email != null) {
                    requestGoogleAuthCode(email)
                } else {
                    onResult(SocialLoginResult.Failure(Provider.GOOGLE))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: GetCredentialCancellationException) {
                onResult(SocialLoginResult.Cancelled)
            } catch (_: GetCredentialException) {
                onResult(SocialLoginResult.Failure(Provider.GOOGLE))
            } catch (_: GoogleIdTokenParsingException) {
                onResult(SocialLoginResult.Failure(Provider.GOOGLE))
            }
        }
    }

    private fun requestGoogleAuthCode(accountName: String) {
        val request = AuthorizationRequest.Builder()
            .setRequestedScopes(GOOGLE_SCOPES)
            .requestOfflineAccess(AppConfig.GOOGLE_WEB_CLIENT_ID)
            .setAccount(Account(accountName, GOOGLE_ACCOUNT_TYPE))
            .build()

        authorizationClient.authorize(request)
            .addOnSuccessListener { authorizationResult ->
                val pendingIntent = authorizationResult.pendingIntent
                if (authorizationResult.hasResolution() && pendingIntent != null) {
                    authorizationLauncher.launch(
                        IntentSenderRequest.Builder(pendingIntent.intentSender).build()
                    )
                } else {
                    onResult(googleResult(authorizationResult.serverAuthCode))
                }
            }
            .addOnFailureListener {
                onResult(SocialLoginResult.Failure(Provider.GOOGLE))
            }
    }

    private fun kakaoResult(authCode: String?): SocialLoginResult = if (authCode.isNullOrEmpty()) {
        SocialLoginResult.Failure(Provider.KAKAO)
    } else {
        SocialLoginResult.Success(
            provider = Provider.KAKAO,
            authCode = authCode,
            redirectUri = "kakao${AppConfig.KAKAO_DEBUG_APPKEY}://oauth"
        )
    }

    private fun Throwable?.isCancelled(): Boolean =
        this is ClientError && reason == ClientErrorCause.Cancelled

    companion object {

        fun googleAuthorizationResult(
            authorizationClient: AuthorizationClient,
            activityResult: ActivityResult
        ): SocialLoginResult {
            if (activityResult.resultCode == Activity.RESULT_CANCELED) return SocialLoginResult.Cancelled

            return try {
                googleResult(authorizationClient.getAuthorizationResultFromIntent(activityResult.data).serverAuthCode)
            } catch (_: ApiException) {
                SocialLoginResult.Failure(Provider.GOOGLE)
            }
        }

        private fun googleResult(authCode: String?): SocialLoginResult =
            if (authCode.isNullOrEmpty()) {
                SocialLoginResult.Failure(Provider.GOOGLE)
            } else {
                SocialLoginResult.Success(
                    provider = Provider.GOOGLE,
                    authCode = authCode,
                    redirectUri = AppConfig.GOOGLE_OAUTH_REDIRECT_URL
                )
            }
    }
}

@Composable
actual fun rememberSocialLoginLauncher(onResult: (SocialLoginResult) -> Unit): SocialLoginLauncher {
    val context = LocalContext.current

    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val authorizationClient = remember(context) { Identity.getAuthorizationClient(context) }

    val currentOnResult by rememberUpdatedState(onResult)

    val authorizationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { activityResult ->
        currentOnResult(
            AndroidSocialLoginLauncher.googleAuthorizationResult(
                authorizationClient,
                activityResult
            )
        )
    }

    return remember(context, authorizationLauncher) {
        AndroidSocialLoginLauncher(
            context = context,
            coroutineScope = coroutineScope,
            credentialManager = credentialManager,
            authorizationClient = authorizationClient,
            authorizationLauncher = authorizationLauncher
        ) { result ->
            currentOnResult(result)
        }
    }
}