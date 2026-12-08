package com.picke.data.feature.classroom.model

import com.picke.data.common.error.requireField
import com.picke.domain.feature.classroom.model.ClassJoinPreviewBoard
import kotlinx.serialization.Serializable

@Serializable
data class ClassJoinRequestDto(
    val inviteCode: String,
    val displayName: String
)

@Serializable
data class ClassJoinPreviewResponseDto(
    val inviteCode: String,
    val name: String,
    val battleTitle: String,
    val battleType: String,
    val memberCount: Int,
    val capacity: Int,
    val closeAt: String?
)

fun ClassJoinPreviewResponseDto.toDomainModel(): ClassJoinPreviewBoard =
    ClassJoinPreviewBoard(
        inviteCode = inviteCode,
        name = name,
        battleTitle = battleTitle,
        battleType = battleType,
        memberCount = memberCount,
        capacity = capacity,
        closeAt = closeAt.requireField("ClassJoinPreviewResponseDto.closeAt")
    )