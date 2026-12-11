package com.picke.presentation.ui.classroom.classmyopinion.model

data class ClassMyOpinionUiState(
    val isLoading: Boolean = true,
    val perspectives: List<ClassMyPerspectiveUiModel>? = null,
    val myDisplayName: String = ""
)