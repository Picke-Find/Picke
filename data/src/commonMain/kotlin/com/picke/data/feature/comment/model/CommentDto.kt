package com.picke.data.feature.comment.model

import com.picke.data.common.error.mapItemOrNull
import com.picke.data.common.error.requireField
import com.picke.domain.feature.comment.model.CommentBoard
import com.picke.domain.feature.comment.model.CommentCreateBoard
import com.picke.domain.feature.comment.model.CommentLikeToggleBoard
import com.picke.domain.feature.comment.model.CommentPageBoard
import com.picke.domain.feature.comment.model.CommentUpdateBoard
import com.picke.domain.feature.comment.model.CommentUserBoard
import kotlinx.serialization.Serializable

@Serializable
data class CommentRequestDto(
    val content: String
)

@Serializable
data class CommentUserDto(
    val userTag: String?,
    val nickname: String?,
    val characterType: String,
    val characterImageUrl: String?
)

@Serializable
data class CommentDto(
    val commentId: Long,
    val user: CommentUserDto,
    val stance: String?,
    val content: String,
    val likeCount: Int,
    val isLiked: Boolean,
    val isMine: Boolean,
    val createdAt: String
)

@Serializable
data class CommentListResponseDto(
    val items: List<CommentDto>,
    val nextCursor: String?,
    val hasNext: Boolean
)

@Serializable
data class CommentCreateResponseDto(
    val commentId: Long,
    val user: CommentUserDto,
    val stance: String?,
    val content: String,
    val likeCount: Int,
    val isLiked: Boolean,
    val isMine: Boolean,
    val createdAt: String
)

@Serializable
data class CommentUpdateResponseDto(
    val commentId: Long,
    val content: String,
    val updatedAt: String
)

@Serializable
data class CommentLikeToggleResponseDto(
    val perspectiveId: Long,
    val likeCount: Int,
    val isLiked: Boolean
)

private fun CommentUserDto.toDomainModel(): CommentUserBoard =
    CommentUserBoard(
        userTag = userTag,
        nickname = nickname.requireField("CommentUserDto.nickname"),
        characterType = characterType,
        characterImageUrl = characterImageUrl
    )

private fun CommentDto.toDomainModel(): CommentBoard =
    CommentBoard(
        commentId = commentId,
        user = user.toDomainModel(),
        stance = stance,
        content = content,
        likeCount = likeCount,
        isLiked = isLiked,
        isMine = isMine,
        createdAt = createdAt
    )

fun CommentListResponseDto.toDomainModel(): CommentPageBoard =
    CommentPageBoard(
        items = items.mapNotNull { item -> mapItemOrNull { item.toDomainModel() } },
        nextCursor = nextCursor,
        hasNext = hasNext
    )

fun CommentCreateResponseDto.toDomainModel(): CommentCreateBoard =
    CommentCreateBoard(
        commentId = commentId,
        user = user.toDomainModel(),
        stance = stance,
        content = content,
        likeCount = likeCount,
        isLiked = isLiked,
        isMine = isMine,
        createdAt = createdAt
    )

fun CommentUpdateResponseDto.toDomainModel(): CommentUpdateBoard =
    CommentUpdateBoard(
        commentId = commentId,
        content = content,
        updatedAt = updatedAt
    )

fun CommentLikeToggleResponseDto.toDomainModel(): CommentLikeToggleBoard =
    CommentLikeToggleBoard(
        perspectiveId = perspectiveId,
        likeCount = likeCount,
        isLiked = isLiked
    )