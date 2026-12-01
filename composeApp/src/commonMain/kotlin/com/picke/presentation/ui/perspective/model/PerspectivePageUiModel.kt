package com.picke.presentation.ui.perspective.model

import com.picke.domain.feature.perspective.model.PerspectivePage

data class PerspectivePageUiModel(
    val perspectives: List<PerspectiveUiModel>,
    val nextCursor: String?,
    val hasNext: Boolean
)

fun PerspectivePage.toUiModel(): PerspectivePageUiModel = PerspectivePageUiModel(
    perspectives = items.map { it.toUiModel() },
    nextCursor = nextCursor,
    hasNext = hasNext && nextCursor != null && items.isNotEmpty()
)