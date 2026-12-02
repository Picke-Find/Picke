package com.picke.domain.common.model

data class CursorPageBoard<T>(
    val items: List<T>,
    val nextCursor: String?,
    val hasNext: Boolean
)