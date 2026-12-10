package com.picke.presentation.ui.vote.model

data class VoteClassInfoUiModel(
    val className: String,
    val deadlineText: String?,
    val isAiBattle: Boolean,
    val isResultView: Boolean
)