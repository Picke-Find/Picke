package com.picke.presentation.ui.classroom.classdetail.model

import com.picke.presentation.ui.classroom.model.ClassBattleUiModel

data class ClassDetailUiState(
    val isLoading: Boolean = true,
    val classInfo: ClassDetailInfoUiModel? = null,
    val battle: ClassBattleUiModel? = null
)