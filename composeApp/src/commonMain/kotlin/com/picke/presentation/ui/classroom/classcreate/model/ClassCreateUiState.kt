package com.picke.presentation.ui.classroom.classcreate.model

data class ClassCreateUiState(
    val method: ClassCreateMethod = ClassCreateMethod.CONTENT,
    val guideMethod: ClassCreateMethod? = null
)