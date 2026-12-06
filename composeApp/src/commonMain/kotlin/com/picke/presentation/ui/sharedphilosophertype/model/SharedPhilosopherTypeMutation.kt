package com.picke.presentation.ui.sharedphilosophertype.model

import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeUiModel

internal sealed interface SharedPhilosopherTypeMutation {

    data class PhilosopherTypeLoaded(val philosopherType: PhilosopherTypeUiModel) :
        SharedPhilosopherTypeMutation

    data object PhilosopherTypeLoadFailed : SharedPhilosopherTypeMutation
}