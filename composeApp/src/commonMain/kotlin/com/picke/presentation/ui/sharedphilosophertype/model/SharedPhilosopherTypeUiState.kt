package com.picke.presentation.ui.sharedphilosophertype.model

import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeUiModel

data class SharedPhilosopherTypeUiState(
    val isLoading: Boolean = true,
    val philosopherType: PhilosopherTypeUiModel? = null
)