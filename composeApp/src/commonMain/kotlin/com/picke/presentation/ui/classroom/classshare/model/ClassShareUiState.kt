package com.picke.presentation.ui.classroom.classshare.model

import com.picke.presentation.ui.classroom.model.ClassBattleUiModel

data class ClassShareUiState(
    val isLoading: Boolean = true,
    val classInfo: ClassShareInfoUiModel? = null,
    val battle: ClassBattleUiModel? = null
)