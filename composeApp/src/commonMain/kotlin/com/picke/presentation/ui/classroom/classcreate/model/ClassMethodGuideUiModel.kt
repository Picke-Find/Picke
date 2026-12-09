package com.picke.presentation.ui.classroom.classcreate.model

import com.picke.resources.Res
import com.picke.resources.class_guide_content_chat_left_message
import com.picke.resources.class_guide_content_chat_left_name
import com.picke.resources.class_guide_content_chat_right_message
import com.picke.resources.class_guide_content_chat_right_name
import com.picke.resources.class_guide_content_description
import com.picke.resources.class_guide_content_headline
import com.picke.resources.class_guide_content_title
import com.picke.resources.class_guide_custom_chat_left_message
import com.picke.resources.class_guide_custom_chat_left_name
import com.picke.resources.class_guide_custom_chat_right_message
import com.picke.resources.class_guide_custom_chat_right_name
import com.picke.resources.class_guide_custom_description
import com.picke.resources.class_guide_custom_headline
import com.picke.resources.class_guide_custom_title
import com.picke.resources.illust_kant
import com.picke.resources.illust_nietzsche
import com.picke.resources.illust_owl
import com.picke.resources.illust_plato
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

data class ClassMethodGuideUiModel(
    val titleRes: StringResource,
    val headlineRes: StringResource,
    val descriptionRes: StringResource,
    val leftAvatarRes: DrawableResource,
    val leftNameRes: StringResource,
    val leftMessageRes: StringResource,
    val rightAvatarRes: DrawableResource,
    val rightNameRes: StringResource,
    val rightMessageRes: StringResource,
    val isUserReply: Boolean
)

fun ClassCreateMethod.toGuideUiModel(): ClassMethodGuideUiModel = when (this) {
    ClassCreateMethod.CONTENT -> {
        ClassMethodGuideUiModel(
            titleRes = Res.string.class_guide_content_title,
            headlineRes = Res.string.class_guide_content_headline,
            descriptionRes = Res.string.class_guide_content_description,
            leftAvatarRes = Res.drawable.illust_kant,
            leftNameRes = Res.string.class_guide_content_chat_left_name,
            leftMessageRes = Res.string.class_guide_content_chat_left_message,
            rightAvatarRes = Res.drawable.illust_nietzsche,
            rightNameRes = Res.string.class_guide_content_chat_right_name,
            rightMessageRes = Res.string.class_guide_content_chat_right_message,
            isUserReply = false
        )
    }

    ClassCreateMethod.AI_TOPIC -> {
        ClassMethodGuideUiModel(
            titleRes = Res.string.class_guide_custom_title,
            headlineRes = Res.string.class_guide_custom_headline,
            descriptionRes = Res.string.class_guide_custom_description,
            leftAvatarRes = Res.drawable.illust_plato,
            leftNameRes = Res.string.class_guide_custom_chat_left_name,
            leftMessageRes = Res.string.class_guide_custom_chat_left_message,
            rightAvatarRes = Res.drawable.illust_owl,
            rightNameRes = Res.string.class_guide_custom_chat_right_name,
            rightMessageRes = Res.string.class_guide_custom_chat_right_message,
            isUserReply = true
        )
    }
}