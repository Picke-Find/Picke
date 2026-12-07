package com.picke.domain.feature.todaybattle.model

data class TodayBattleBoard(
    val items: List<TodayBattleItem>,
    val totalCount: Int
)

data class TodayBattleItem(
    val battleId: Long,
    val title: String,
    val summary: String,
    val thumbnailUrl: String?,
    val viewCount: Int,
    val participantsCount: Long,
    val audioDuration: Int,
    val tags: List<TodayBattleTag>,
    val options: List<TodayBattleOption>,
    val commentCount: Long
)

data class TodayBattleTag(
    val tagId: Long,
    val name: String,
    val type: String
)

data class TodayBattleOption(
    val optionId: Long,
    val title: String,
    val representative: String,
    val stance: String,
    val imageUrl: String?
)