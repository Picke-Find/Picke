package com.picke.presentation.ui.comment.model

import com.picke.presentation.ui.perspective.model.PerspectiveUiModel

internal sealed interface CommentMutation {

    data class PerspectiveLoaded(val perspective: PerspectiveUiModel) : CommentMutation

    data object PerspectiveLoadFailed : CommentMutation
}