package com.picke.presentation.ui.my.philosophertype.model

internal sealed interface PhilosopherTypeMutation {

    data class PhilosopherTypeLoaded(
        val philosopherType: PhilosopherTypeUiModel?
    ) : PhilosopherTypeMutation

    data object PhilosopherTypeLoadFailed : PhilosopherTypeMutation
}