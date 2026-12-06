package com.picke.data.feature.alarm.model

import com.picke.data.common.error.requireField
import com.picke.domain.common.model.CursorPageBoard
import com.picke.domain.feature.alarm.model.AlarmDetailBoard
import com.picke.domain.feature.alarm.model.AlarmItemBoard
import kotlinx.serialization.Serializable

@Serializable
data class AlarmItemDto(
    val notificationId: Long,
    val category: String,
    val detailCode: String,
    val title: String,
    val body: String?,
    val referenceId: Long?,
    val perspectiveId: Long?,
    val isRead: Boolean,
    val createdAt: String
)

@Serializable
data class AlarmPageDto(
    val items: List<AlarmItemDto>,
    val hasNext: Boolean
)

@Serializable
data class AlarmDetailDto(
    val notificationId: Long,
    val category: String,
    val detailCode: String,
    val title: String,
    val body: String?,
    val referenceId: Long?,
    val perspectiveId: Long?,
    val isRead: Boolean,
    val createdAt: String,
    val readAt: String?
)

@Serializable
data class AlarmUnreadDto(
    val hasUnread: Boolean
)

fun AlarmPageDto.toDomainModel(page: Int): CursorPageBoard<AlarmItemBoard> {
    val nextPage = page + 1
    return CursorPageBoard(
        items = items.map { it.toDomainModel() },
        nextCursor = if (hasNext) nextPage.toString() else null,
        hasNext = hasNext
    )
}

private fun AlarmItemDto.toDomainModel(): AlarmItemBoard =
    AlarmItemBoard(
        notificationId = notificationId,
        perspectiveId = perspectiveId,
        category = category,
        detailCode = detailCode,
        title = title,
        body = body,
        referenceId = referenceId,
        isRead = isRead,
        createdAt = createdAt
    )

fun AlarmDetailDto.toDomainModel(): AlarmDetailBoard =
    AlarmDetailBoard(
        notificationId = notificationId,
        perspectiveId = perspectiveId,
        category = category,
        detailCode = detailCode,
        title = title,
        body = body.requireField("AlarmDetailDto.body"),
        referenceId = referenceId,
        isRead = isRead,
        createdAt = createdAt,
        readAt = readAt
    )