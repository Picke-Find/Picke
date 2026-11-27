package com.picke.presentation.ui.my.setting.policy.model

import com.picke.config.AppConfig
import com.picke.resources.Res
import com.picke.resources.policy_title_privacy
import com.picke.resources.policy_title_terms
import org.jetbrains.compose.resources.StringResource

enum class PolicyDocument(val titleRes: StringResource) {
    TERMS_OF_SERVICE(Res.string.policy_title_terms),
    PRIVACY_POLICY(Res.string.policy_title_privacy);

    val url: String
        get() = when (this) {
            TERMS_OF_SERVICE -> AppConfig.TERMS_OF_SERVICE_URL
            PRIVACY_POLICY -> AppConfig.PRIVACY_POLICY_URL
        }
}