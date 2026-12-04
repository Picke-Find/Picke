package com.picke.data.feature.mypage.model

import com.picke.data.common.error.mapItemOrNull
import com.picke.data.common.error.requireField
import com.picke.domain.feature.mypage.model.CreditHistoryItem
import com.picke.domain.feature.mypage.model.CreditHistoryPage
import com.picke.domain.feature.mypage.model.MyBattleRecordItem
import com.picke.domain.feature.mypage.model.MyBattleRecordPage
import com.picke.domain.feature.mypage.model.MyContentActivityAuthor
import com.picke.domain.feature.mypage.model.MyContentActivityItem
import com.picke.domain.feature.mypage.model.MyContentActivityPage
import com.picke.domain.feature.mypage.model.MyPageInfoBoard
import com.picke.domain.feature.mypage.model.MyPhilosopher
import com.picke.domain.feature.mypage.model.MyProfile
import com.picke.domain.feature.mypage.model.MyTier
import com.picke.domain.feature.mypage.model.NotificationSettingsBoard
import kotlinx.serialization.Serializable

@Serializable
data class MyProfileDto(
    val userTag: String,
    val nickname: String?,
    val characterType: String,
    val characterLabel: String,
    val characterImageUrl: String,
    val mannerTemperature: Double?
)

@Serializable
data class MyPhilosopherDto(
    val philosopherType: String,
    val philosopherLabel: String,
    val typeName: String,
    val description: String,
    val keywordTags: List<String>?,
    val imageUrl: String
)

@Serializable
data class MyTierDto(
    val tierCode: String,
    val tierLabel: String,
    val currentPoint: Int
)

@Serializable
data class MyPageInfoDto(
    val profile: MyProfileDto,
    val philosopher: MyPhilosopherDto?,
    val tier: MyTierDto
)

@Serializable
data class NotificationSettingsDto(
    val newBattleEnabled: Boolean,
    val battleResultEnabled: Boolean,
    val commentReplyEnabled: Boolean,
    val newCommentEnabled: Boolean,
    val contentLikeEnabled: Boolean,
    val marketingEventEnabled: Boolean
)

@Serializable
data class UpdateNotificationSettingsRequestDto(
    val newBattleEnabled: Boolean,
    val battleResultEnabled: Boolean,
    val commentReplyEnabled: Boolean,
    val newCommentEnabled: Boolean,
    val contentLikeEnabled: Boolean,
    val marketingEventEnabled: Boolean
)

@Serializable
data class MyBattleRecordItemDto(
    val battleId: String,
    val recordId: String,
    val voteSide: String?,
    val category: String?,
    val title: String,
    val summary: String?,
    val createdAt: String
)

@Serializable
data class MyBattleRecordPageResponseDto(
    val items: List<MyBattleRecordItemDto>,
    val nextOffset: Int?,
    val hasNext: Boolean
)

@Serializable
data class MyContentActivityAuthorDto(
    val userTag: String,
    val nickname: String?,
    val characterType: String?,
    val characterImageUrl: String?
)

@Serializable
data class MyContentActivityItemDto(
    val activityId: String,
    val activityType: String,
    val perspectiveId: String,
    val battleId: String,
    val battleTitle: String?,
    val author: MyContentActivityAuthorDto,
    val voteSide: String?,
    val optionTitle: String?,
    val content: String,
    val likeCount: Int,
    val createdAt: String
)

@Serializable
data class MyContentActivityPageResponseDto(
    val items: List<MyContentActivityItemDto>,
    val nextOffset: Int?,
    val hasNext: Boolean
)

@Serializable
data class CreditHistoryItemDto(
    val id: Long,
    val creditType: String,
    val amount: Int,
    val referenceId: Long,
    val createdAt: String
)

@Serializable
data class CreditHistoryPageResponseDto(
    val items: List<CreditHistoryItemDto>,
    val nextOffset: Int?,
    val hasNext: Boolean
)

fun MyPageInfoDto.toDomainModel(): MyPageInfoBoard =
    MyPageInfoBoard(
        profile = profile.toDomainModel(),
        philosopher = philosopher?.toDomainModel(),
        tier = tier.toDomainModel()
    )

private fun MyProfileDto.toDomainModel(): MyProfile =
    MyProfile(
        userTag = userTag,
        nickname = nickname.requireField("MyProfileDto.nickname"),
        characterType = characterType,
        characterLabel = characterLabel,
        characterImageUrl = characterImageUrl,
        mannerTemperature = mannerTemperature.requireField("MyProfileDto.mannerTemperature")
    )

private fun MyPhilosopherDto.toDomainModel(): MyPhilosopher =
    MyPhilosopher(
        philosopherType = philosopherType,
        philosopherLabel = philosopherLabel,
        typeName = typeName,
        description = description,
        keywordTags = keywordTags ?: emptyList(),
        imageUrl = imageUrl
    )

private fun MyTierDto.toDomainModel(): MyTier =
    MyTier(
        tierCode = tierCode,
        tierLabel = tierLabel,
        currentPoint = currentPoint
    )

fun NotificationSettingsDto.toDomainModel(): NotificationSettingsBoard =
    NotificationSettingsBoard(
        newBattleEnabled = newBattleEnabled,
        battleResultEnabled = battleResultEnabled,
        commentReplyEnabled = commentReplyEnabled,
        newCommentEnabled = newCommentEnabled,
        contentLikeEnabled = contentLikeEnabled,
        marketingEventEnabled = marketingEventEnabled
    )

fun MyBattleRecordPageResponseDto.toDomainModel(): MyBattleRecordPage =
    MyBattleRecordPage(
        items = items.mapNotNull { item -> mapItemOrNull { item.toDomainModel() } },
        nextCursor = nextOffset?.toString(),
        hasNext = hasNext
    )

private fun MyBattleRecordItemDto.toDomainModel(): MyBattleRecordItem =
    MyBattleRecordItem(
        battleId = battleId.toLongOrNull().requireField("MyBattleRecordItemDto.battleId"),
        recordId = recordId.toLongOrNull().requireField("MyBattleRecordItemDto.recordId"),
        voteSide = voteSide,
        category = category,
        title = title,
        summary = summary,
        createdAt = createdAt
    )

fun MyContentActivityPageResponseDto.toDomainModel(): MyContentActivityPage =
    MyContentActivityPage(
        items = items.mapNotNull { item -> mapItemOrNull { item.toDomainModel() } },
        nextCursor = nextOffset?.toString(),
        hasNext = hasNext
    )

private fun MyContentActivityItemDto.toDomainModel(): MyContentActivityItem =
    MyContentActivityItem(
        activityId = activityId.toLongOrNull().requireField("MyContentActivityItemDto.activityId"),
        activityType = activityType,
        perspectiveId = perspectiveId.toLongOrNull().requireField("MyContentActivityItemDto.perspectiveId"),
        battleId = battleId.toLongOrNull().requireField("MyContentActivityItemDto.battleId"),
        battleTitle = battleTitle,
        author = author.toDomainModel(),
        voteSide = voteSide,
        optionTitle = optionTitle,
        content = content,
        likeCount = likeCount,
        createdAt = createdAt
    )

private fun MyContentActivityAuthorDto.toDomainModel(): MyContentActivityAuthor =
    MyContentActivityAuthor(
        userTag = userTag,
        nickname = nickname.requireField("MyContentActivityAuthorDto.nickname"),
        characterType = characterType,
        characterImageUrl = characterImageUrl
    )

fun CreditHistoryPageResponseDto.toDomainModel(): CreditHistoryPage =
    CreditHistoryPage(
        items = items.map { it.toDomainModel() },
        nextCursor = nextOffset?.toString(),
        hasNext = hasNext
    )

private fun CreditHistoryItemDto.toDomainModel(): CreditHistoryItem =
    CreditHistoryItem(
        id = id,
        creditType = creditType,
        amount = amount,
        referenceId = referenceId,
        createdAt = createdAt
    )