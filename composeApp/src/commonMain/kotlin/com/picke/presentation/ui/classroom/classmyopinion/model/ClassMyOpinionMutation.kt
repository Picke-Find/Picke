package com.picke.presentation.ui.classroom.classmyopinion.model

internal sealed interface ClassMyOpinionMutation {

    data class MyOpinionLoaded(
        val perspectives: List<ClassMyPerspectiveUiModel>,
        val myDisplayName: String
    ) : ClassMyOpinionMutation

    data object MyOpinionLoadFailed : ClassMyOpinionMutation
}