package com.picke.presentation.ui.classroom.classresult.model

import com.picke.domain.feature.classroom.model.ClassResultFeedbackBoard
import com.picke.resources.Res
import com.picke.resources.class_result_next_focus
import com.picke.resources.class_result_next_question
import com.picke.resources.class_result_strength
import org.jetbrains.compose.resources.StringResource

data class ClassResultFeedbackItemUiModel(
    val titleRes: StringResource,
    val content: String
)

fun ClassResultFeedbackBoard.toFeedbackItems(): List<ClassResultFeedbackItemUiModel> = listOf(
    ClassResultFeedbackItemUiModel(
        titleRes = Res.string.class_result_strength,
        content = strength.body
    ),
    ClassResultFeedbackItemUiModel(
        titleRes = Res.string.class_result_next_focus,
        content = nextFocus.body
    ),
    ClassResultFeedbackItemUiModel(
        titleRes = Res.string.class_result_next_question,
        content = nextQuestion
    )
)