package com.picke.domain.feature.explore.model

import com.picke.domain.common.model.CursorPageBoard

typealias ExplorePageBoard = CursorPageBoard<ExploreItemBoard>

data class ExploreTagBoard(
    val tagId: Long,
    val name: String,
    val type: String
)

data class ExploreItemBoard(
    val battleId: Long,
    val thumbnailUrl: String,
    val title: String,
    val summary: String,
    val tags: List<ExploreTagBoard>,
    val audioDuration: Int,
    val viewCount: Int
)