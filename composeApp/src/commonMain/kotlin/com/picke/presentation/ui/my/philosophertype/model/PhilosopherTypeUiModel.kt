package com.picke.presentation.ui.my.philosophertype.model

import com.picke.domain.feature.mypage.model.FavoriteTopic
import com.picke.domain.feature.mypage.model.MyPhilosopher
import com.picke.domain.feature.mypage.model.PhilosopherTypeBoard
import com.picke.domain.feature.mypage.model.PhilosopherTypeScores
import com.picke.domain.feature.mypage.model.PreferenceReport

data class PhilosopherTypeUiModel(
    val myPhilosopher: PhilosopherCardUiModel,
    val bestMatch: PhilosopherCardUiModel,
    val worstMatch: PhilosopherCardUiModel,
    val traits: List<PhilosopherTraitUiModel>,
    val preferenceReport: PreferenceReportUiModel
)

data class PhilosopherCardUiModel(
    val philosopherLabel: String,
    val description: String,
    val keywordTags: List<String>,
    val imageUrl: String
)

data class PhilosopherTraitUiModel(
    val trait: PhilosopherTrait,
    val score: Int
)

data class PreferenceReportUiModel(
    val totalParticipation: Int,
    val opinionChanges: Int,
    val battleWinRate: Int,
    val favoriteTopics: List<FavoriteTopicUiModel>
)

data class FavoriteTopicUiModel(
    val rank: Int,
    val tagName: String,
    val participationCount: Int
)

fun PhilosopherTypeBoard.toUiModel(): PhilosopherTypeUiModel =
    PhilosopherTypeUiModel(
        myPhilosopher = myCard.toCardUiModel(),
        bestMatch = bestMatchCard.toCardUiModel(),
        worstMatch = worstMatchCard.toCardUiModel(),
        traits = scores.toTraitUiModels(),
        preferenceReport = preferenceReport.toUiModel()
    )

private fun MyPhilosopher.toCardUiModel(): PhilosopherCardUiModel =
    PhilosopherCardUiModel(
        philosopherLabel = philosopherLabel,
        description = description,
        keywordTags = keywordTags,
        imageUrl = imageUrl
    )

private fun PhilosopherTypeScores.toTraitUiModels(): List<PhilosopherTraitUiModel> =
    listOf(
        PhilosopherTraitUiModel(trait = PhilosopherTrait.PRINCIPLE, score = principle),
        PhilosopherTraitUiModel(trait = PhilosopherTrait.REASON, score = reason),
        PhilosopherTraitUiModel(trait = PhilosopherTrait.INDIVIDUAL, score = individual),
        PhilosopherTraitUiModel(trait = PhilosopherTrait.CHANGE, score = change),
        PhilosopherTraitUiModel(trait = PhilosopherTrait.INNER, score = inner),
        PhilosopherTraitUiModel(trait = PhilosopherTrait.IDEAL, score = ideal)
    )

private fun PreferenceReport.toUiModel(): PreferenceReportUiModel =
    PreferenceReportUiModel(
        totalParticipation = totalParticipation,
        opinionChanges = opinionChanges,
        battleWinRate = battleWinRate,
        favoriteTopics = favoriteTopics.map { it.toUiModel() }
    )

private fun FavoriteTopic.toUiModel(): FavoriteTopicUiModel =
    FavoriteTopicUiModel(
        rank = rank,
        tagName = tagName,
        participationCount = participationCount
    )