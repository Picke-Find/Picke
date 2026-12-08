package com.picke.data.feature.classroom.model

import com.picke.data.common.error.requireField
import com.picke.domain.feature.classroom.model.MyClassBoard
import kotlinx.serialization.Serializable

@Serializable
data class MyClassResponseDto(
    val classId: Long,
    val name: String,
    val myRole: String?,
    val battleId: Long,
    val battleTitle: String,
    val battleThumbnailUrl: String?,
    val battleType: String,
    val memberCount: Int,
    val activeMemberCount: Int,
    val capacity: Int,
    val closeAt: String?,
    val closed: Boolean,
    val createdAt: String
)

fun MyClassResponseDto.toDomainModel(): MyClassBoard =
    MyClassBoard(
        classId = classId,
        name = name,
        myRole = myRole.requireField("MyClassResponseDto.myRole"),
        battleId = battleId,
        battleTitle = battleTitle,
        battleThumbnailUrl = battleThumbnailUrl,
        battleType = battleType,
        memberCount = memberCount,
        activeMemberCount = activeMemberCount,
        capacity = capacity,
        closeAt = closeAt.requireField("MyClassResponseDto.closeAt"),
        closed = closed,
        createdAt = createdAt
    )