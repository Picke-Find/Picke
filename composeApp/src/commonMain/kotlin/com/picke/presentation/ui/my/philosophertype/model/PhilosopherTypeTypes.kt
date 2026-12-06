package com.picke.presentation.ui.my.philosophertype.model

enum class PhilosopherTrait {
    PRINCIPLE,
    REASON,
    INDIVIDUAL,
    CHANGE,
    INNER,
    IDEAL
}

enum class PhilosopherMatchType {
    BEST,
    WORST
}

sealed interface PhilosopherTypeLoadState {

    data object Loading : PhilosopherTypeLoadState

    data object Locked : PhilosopherTypeLoadState

    data class Loaded(val philosopherType: PhilosopherTypeUiModel) : PhilosopherTypeLoadState

    data object LoadFailed : PhilosopherTypeLoadState
}