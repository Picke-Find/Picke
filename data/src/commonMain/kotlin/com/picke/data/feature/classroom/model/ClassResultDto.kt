package com.picke.data.feature.classroom.model

import com.picke.data.common.error.requireField
import com.picke.domain.feature.classroom.model.ClassResultBoard
import com.picke.domain.feature.classroom.model.ClassResultCheckpointBoard
import com.picke.domain.feature.classroom.model.ClassResultCheckpointOptionBoard
import com.picke.domain.feature.classroom.model.ClassResultInsightBoard
import com.picke.domain.feature.classroom.model.ClassResultInsightEvidenceBoard
import com.picke.domain.feature.classroom.model.ClassResultOptionBoard
import com.picke.domain.feature.classroom.model.ClassResultStatsBoard
import kotlinx.serialization.Serializable

@Serializable
data class ClassResultResponseDto(
    val classId: Long,
    val myRole: String,
    val closeAt: String?,
    val closed: Boolean,
    val viewableUntil: String?,
    val statsBasis: String,
    val cutoffAt: String?,
    val stats: ClassResultStatsDto,
    val myReportState: String?,
    val insightState: String?
)

@Serializable
data class ClassResultStatsDto(
    val activeMemberCount: Int,
    val completedCount: Int,
    val participationRate: Double,
    val commentWriterCount: Int,
    val commentRate: Double,
    val postVoteCount: Int,
    val midVoteEnabled: Boolean,
    val midVoteCount: Int,
    val options: List<ClassResultOptionDto>,
    val midVoteCheckpoints: List<ClassResultCheckpointDto>
)

@Serializable
data class ClassResultOptionDto(
    val optionId: Long,
    val title: String,
    val stance: String?,
    val preVoteCount: Int,
    val postVoteCount: Int,
    val postVoteRatio: Double
)

@Serializable
data class ClassResultCheckpointDto(
    val checkpointId: Long,
    val voteCount: Int,
    val options: List<ClassResultCheckpointOptionDto>
)

@Serializable
data class ClassResultCheckpointOptionDto(
    val optionId: Long,
    val label: String,
    val voteCount: Int,
    val ratio: Double
)

@Serializable
data class ClassResultInsightResponseDto(
    val classId: Long,
    val state: String,
    val retryable: Boolean,
    val cutoffAt: String?,
    val generatedAt: String?,
    val insightText: String?,
    val coverage: String?,
    val excludedCount: Int,
    val evidence: List<ClassResultInsightEvidenceDto>,
    val highlights: List<ClassResultInsightEvidenceDto>,
    val bestComment: String?,
    val mostDebatedComment: String?
)

@Serializable
data class ClassResultInsightEvidenceDto(
    val sourceType: String,
    val id: Long,
    val optionId: Long,
    val stance: String?,
    val content: String,
    val createdAt: String
)

fun ClassResultResponseDto.toDomainModel(): ClassResultBoard = ClassResultBoard(
    classId = classId,
    myRole = myRole,
    closeAt = closeAt.requireField("ClassResultResponseDto.closeAt"),
    closed = closed,
    viewableUntil = viewableUntil,
    statsBasis = statsBasis,
    cutoffAt = cutoffAt,
    stats = stats.toDomainModel(),
    myReportState = myReportState,
    insightState = insightState
)

fun ClassResultStatsDto.toDomainModel(): ClassResultStatsBoard = ClassResultStatsBoard(
    activeMemberCount = activeMemberCount,
    completedCount = completedCount,
    participationRate = participationRate,
    commentWriterCount = commentWriterCount,
    commentRate = commentRate,
    postVoteCount = postVoteCount,
    midVoteEnabled = midVoteEnabled,
    midVoteCount = midVoteCount,
    options = options.map { it.toDomainModel() },
    midVoteCheckpoints = midVoteCheckpoints.map { it.toDomainModel() }
)

fun ClassResultOptionDto.toDomainModel(): ClassResultOptionBoard = ClassResultOptionBoard(
    optionId = optionId,
    title = title,
    stance = stance,
    preVoteCount = preVoteCount,
    postVoteCount = postVoteCount,
    postVoteRatio = postVoteRatio
)

fun ClassResultCheckpointDto.toDomainModel(): ClassResultCheckpointBoard =
    ClassResultCheckpointBoard(
        checkpointId = checkpointId,
        voteCount = voteCount,
        options = options.map { it.toDomainModel() }
    )

fun ClassResultCheckpointOptionDto.toDomainModel(): ClassResultCheckpointOptionBoard =
    ClassResultCheckpointOptionBoard(
        optionId = optionId,
        label = label,
        voteCount = voteCount,
        ratio = ratio
    )

fun ClassResultInsightResponseDto.toDomainModel(): ClassResultInsightBoard =
    ClassResultInsightBoard(
        classId = classId,
        state = state,
        retryable = retryable,
        cutoffAt = cutoffAt,
        generatedAt = generatedAt,
        insightText = insightText,
        coverage = coverage,
        excludedCount = excludedCount,
        evidence = evidence.map { it.toDomainModel() },
        highlights = highlights.map { it.toDomainModel() },
        bestComment = bestComment,
        mostDebatedComment = mostDebatedComment
    )

fun ClassResultInsightEvidenceDto.toDomainModel(): ClassResultInsightEvidenceBoard =
    ClassResultInsightEvidenceBoard(
        sourceType = sourceType,
        id = id,
        optionId = optionId,
        stance = stance,
        content = content,
        createdAt = createdAt
    )