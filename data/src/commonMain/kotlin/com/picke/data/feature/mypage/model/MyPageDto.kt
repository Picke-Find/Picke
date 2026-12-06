package com.picke.data.feature.mypage.model

import com.picke.data.common.error.mapItemOrNull
import com.picke.data.common.error.requireField
import com.picke.domain.feature.mypage.model.ContentHistoryAuthor
import com.picke.domain.feature.mypage.model.ContentHistoryItem
import com.picke.domain.feature.mypage.model.ContentHistoryPage
import com.picke.domain.feature.mypage.model.DiscussionHistoryItem
import com.picke.domain.feature.mypage.model.DiscussionHistoryPage
import com.picke.domain.feature.mypage.model.FavoriteTopic
import com.picke.domain.feature.mypage.model.MyPageInfoBoard
import com.picke.domain.feature.mypage.model.MyPhilosopher
import com.picke.domain.feature.mypage.model.MyProfile
import com.picke.domain.feature.mypage.model.MyTier
import com.picke.domain.feature.mypage.model.NotificationSettingsBoard
import com.picke.domain.feature.mypage.model.PhilosopherTypeBoard
import com.picke.domain.feature.mypage.model.PhilosopherTypeScores
import com.picke.domain.feature.mypage.model.PointHistoryItem
import com.picke.domain.feature.mypage.model.PointHistoryPage
import com.picke.domain.feature.mypage.model.PreferenceReport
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
data class FavoriteTopicDto(
    val rank: Int,
    val tagName: String,
    val participationCount: Int
)

@Serializable
data class PhilosopherTypeScoresDto(
    val principle: Int,
    val reason: Int,
    val individual: Int,
    val change: Int,
    val inner: Int,
    val ideal: Int
)

@Serializable
data class PreferenceReportDto(
    val totalParticipation: Int,
    val opinionChanges: Int,
    val battleWinRate: Int,
    val favoriteTopics: List<FavoriteTopicDto>?
)

@Serializable
data class PhilosopherTypeDto(
    val myCard: MyPhilosopherDto,
    val bestMatchCard: MyPhilosopherDto,
    val worstMatchCard: MyPhilosopherDto,
    val scores: PhilosopherTypeScoresDto,
    val preferenceReport: PreferenceReportDto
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
data class DiscussionHistoryItemDto(
    val battleId: String,
    val recordId: String,
    val voteSide: String?,
    val category: String?,
    val title: String,
    val summary: String?,
    val createdAt: String
)

@Serializable
data class DiscussionHistoryPageResponseDto(
    val items: List<DiscussionHistoryItemDto>,
    val nextOffset: Int?,
    val hasNext: Boolean
)

@Serializable
data class ContentHistoryAuthorDto(
    val userTag: String,
    val nickname: String?,
    val characterType: String?,
    val characterImageUrl: String?
)

@Serializable
data class ContentHistoryItemDto(
    val activityId: String,
    val activityType: String,
    val perspectiveId: String,
    val battleId: String,
    val battleTitle: String?,
    val author: ContentHistoryAuthorDto,
    val voteSide: String?,
    val optionTitle: String?,
    val content: String,
    val likeCount: Int,
    val createdAt: String
)

@Serializable
data class ContentHistoryPageResponseDto(
    val items: List<ContentHistoryItemDto>,
    val nextOffset: Int?,
    val hasNext: Boolean
)

@Serializable
data class PointHistoryItemDto(
    val id: Long,
    val creditType: String,
    val amount: Int,
    val referenceId: Long,
    val createdAt: String
)

@Serializable
data class PointHistoryPageResponseDto(
    val items: List<PointHistoryItemDto>,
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

fun PhilosopherTypeDto.toDomainModel(): PhilosopherTypeBoard =
    PhilosopherTypeBoard(
        myCard = myCard.toDomainModel(),
        bestMatchCard = bestMatchCard.toDomainModel(),
        worstMatchCard = worstMatchCard.toDomainModel(),
        scores = scores.toDomainModel(),
        preferenceReport = preferenceReport.toDomainModel()
    )

private fun PhilosopherTypeScoresDto.toDomainModel(): PhilosopherTypeScores =
    PhilosopherTypeScores(
        principle = principle,
        reason = reason,
        individual = individual,
        change = change,
        inner = inner,
        ideal = ideal
    )

private fun PreferenceReportDto.toDomainModel(): PreferenceReport =
    PreferenceReport(
        totalParticipation = totalParticipation,
        opinionChanges = opinionChanges,
        battleWinRate = battleWinRate,
        favoriteTopics = favoriteTopics.orEmpty().map { it.toDomainModel() }
    )

private fun FavoriteTopicDto.toDomainModel(): FavoriteTopic =
    FavoriteTopic(
        rank = rank,
        tagName = tagName,
        participationCount = participationCount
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

fun DiscussionHistoryPageResponseDto.toDomainModel(): DiscussionHistoryPage =
    DiscussionHistoryPage(
        items = items.mapNotNull { item -> mapItemOrNull { item.toDomainModel() } },
        nextCursor = nextOffset?.toString(),
        hasNext = hasNext
    )

private fun DiscussionHistoryItemDto.toDomainModel(): DiscussionHistoryItem =
    DiscussionHistoryItem(
        battleId = battleId.toLongOrNull().requireField("DiscussionHistoryItemDto.battleId"),
        recordId = recordId.toLongOrNull().requireField("DiscussionHistoryItemDto.recordId"),
        voteSide = voteSide,
        category = category,
        title = title,
        summary = summary,
        createdAt = createdAt
    )

fun ContentHistoryPageResponseDto.toDomainModel(): ContentHistoryPage =
    ContentHistoryPage(
        items = items.mapNotNull { item -> mapItemOrNull { item.toDomainModel() } },
        nextCursor = nextOffset?.toString(),
        hasNext = hasNext
    )

private fun ContentHistoryItemDto.toDomainModel(): ContentHistoryItem =
    ContentHistoryItem(
        activityId = activityId.toLongOrNull().requireField("ContentHistoryItemDto.activityId"),
        activityType = activityType,
        perspectiveId = perspectiveId.toLongOrNull().requireField("ContentHistoryItemDto.perspectiveId"),
        battleId = battleId.toLongOrNull().requireField("ContentHistoryItemDto.battleId"),
        battleTitle = battleTitle,
        author = author.toDomainModel(),
        voteSide = voteSide,
        optionTitle = optionTitle,
        content = content,
        likeCount = likeCount,
        createdAt = createdAt
    )

private fun ContentHistoryAuthorDto.toDomainModel(): ContentHistoryAuthor =
    ContentHistoryAuthor(
        userTag = userTag,
        nickname = nickname.requireField("ContentHistoryAuthorDto.nickname"),
        characterType = characterType,
        characterImageUrl = characterImageUrl
    )

fun PointHistoryPageResponseDto.toDomainModel(): PointHistoryPage =
    PointHistoryPage(
        items = items.map { it.toDomainModel() },
        nextCursor = nextOffset?.toString(),
        hasNext = hasNext
    )

private fun PointHistoryItemDto.toDomainModel(): PointHistoryItem =
    PointHistoryItem(
        id = id,
        creditType = creditType,
        amount = amount,
        referenceId = referenceId,
        createdAt = createdAt
    )