package com.picke.presentation.ui.my.model

import com.picke.domain.feature.mypage.model.MyPhilosopher

data class MyPhilosopherUiModel(
    val philosopherLabel: String,
    val imageUrl: String
)

fun MyPhilosopher.toUiModel(): MyPhilosopherUiModel =
    MyPhilosopherUiModel(
        philosopherLabel = philosopherLabel,
        imageUrl = imageUrl
    )