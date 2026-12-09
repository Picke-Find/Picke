package com.picke.presentation.ui.classroom.classcreate.model

import com.picke.resources.Res
import com.picke.resources.class_category_art
import com.picke.resources.class_category_history
import com.picke.resources.class_category_literature
import com.picke.resources.class_category_philosophy
import com.picke.resources.class_category_science
import com.picke.resources.class_category_society
import com.picke.resources.class_level_advanced
import com.picke.resources.class_level_beginner
import com.picke.resources.class_level_intermediate
import org.jetbrains.compose.resources.StringResource

enum class ClassCreateStep {
    METHOD,
    CONDITION,
    SELECTION,
    SETTING
}

enum class ClassCreateMethod {
    CONTENT,
    AI_TOPIC
}

enum class ClassLevel(
    val labelRes: StringResource,
    val apiValue: String
) {
    BEGINNER(Res.string.class_level_beginner, "BEGINNER"),
    INTERMEDIATE(Res.string.class_level_intermediate, "INTERMEDIATE"),
    ADVANCED(Res.string.class_level_advanced, "ADVANCED")
}

enum class ClassCategory(
    val labelRes: StringResource,
    val apiValue: String
) {
    PHILOSOPHY(Res.string.class_category_philosophy, "철학"),
    SOCIETY(Res.string.class_category_society, "사회"),
    LITERATURE(Res.string.class_category_literature, "문학"),
    SCIENCE(Res.string.class_category_science, "과학"),
    ART(Res.string.class_category_art, "예술"),
    HISTORY(Res.string.class_category_history, "역사")
}

enum class ClassTopicSuggestStatus {
    NONE,
    GENERATING,
    SUCCEEDED,
    NEEDS_CLARIFICATION,
    FAILED;

    companion object {
        fun from(value: String): ClassTopicSuggestStatus =
            entries.firstOrNull { it.name == value } ?: FAILED
    }
}

enum class ClassCreateDialog {
    BATTLE_SEARCH_FAILED,
    TOPIC_GENERATION_FAILED,
    TOPIC_CLARIFICATION_NEEDED,
    TOPIC_GENERATING,
    TOPIC_RATE_LIMITED,
    CLASS_CREATION_FAILED,
    TICKET_EXPIRED
}