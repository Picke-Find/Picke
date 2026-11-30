package com.picke.presentation.util

import com.picke.config.AppConfig
import com.picke.domain.feature.scenario.model.ScenarioBoard
import com.picke.domain.feature.scenario.model.ScenarioNode
import com.picke.domain.feature.scenario.model.ScenarioOption
import com.picke.domain.feature.scenario.model.ScenarioScript
import com.picke.domain.feature.scenario.model.SpeakerType
import com.picke.presentation.ui.home.model.HomeBestBattleUiModel
import com.picke.presentation.ui.home.model.HomeBestCommentUiModel
import com.picke.presentation.ui.home.model.HomeEditorPickUiModel
import com.picke.presentation.ui.home.model.HomeNewBattleUiModel
import com.picke.presentation.ui.home.model.HomeTrendingBattleUiModel
import com.picke.presentation.ui.vote.model.BattleDetailUiModel
import com.picke.presentation.ui.vote.model.BattleOptionUiModel

private const val DUMMY_PERSPECTIVE_CONTENT_COUNT = 20

object DummyData {

    val dummyPerspectiveContents = List(DUMMY_PERSPECTIVE_CONTENT_COUNT) { index -> "더미 댓글 ${index + 1}" }

    val dummyScenarioBoard = ScenarioBoard(
        battleId = "1",
        title = "더미 시나리오",
        philosophers = emptyList(),
        isInteractive = true,
        startNodeId = "오프닝",
        recommendedPathKey = ScenarioAudioKey.PATH_A,
        audios = mapOf(
            ScenarioAudioKey.PATH_A to AppConfig.SCENARIO_TEST_AUDIO_URL_A,
            ScenarioAudioKey.PATH_B to AppConfig.SCENARIO_TEST_AUDIO_URL_B
        ),
        nodes = listOf(
            ScenarioNode(
                nodeId = "오프닝",
                nodeName = "오프닝",
                audioDuration = 30,
                autoNextNodeId = "1라운드",
                scripts = listOf(
                    ScenarioScript(
                        scriptId = "1",
                        startTimeMs = 0L,
                        speakerType = SpeakerType.NARRATOR,
                        speakerName = null,
                        text = "더미 오프닝 대사"
                    )
                ),
                interactiveOptions = emptyList()
            ),
            ScenarioNode(
                nodeId = "1라운드",
                nodeName = "1라운드",
                audioDuration = 56,
                autoNextNodeId = null,
                scripts = listOf(
                    ScenarioScript(
                        scriptId = "2",
                        startTimeMs = 30_295L,
                        speakerType = SpeakerType.A,
                        speakerName = "A",
                        text = "더미 1라운드 대사"
                    )
                ),
                interactiveOptions = listOf(
                    ScenarioOption(optionId = 1L, label = "A 경로", nextNodeId = "2라운드_A"),
                    ScenarioOption(optionId = 2L, label = "B 경로", nextNodeId = "2라운드_B")
                )
            ),
            ScenarioNode(
                nodeId = "2라운드_A",
                nodeName = "2라운드_A",
                audioDuration = 45,
                autoNextNodeId = null,
                scripts = listOf(
                    ScenarioScript(
                        scriptId = "3",
                        startTimeMs = 86_295L,
                        speakerType = SpeakerType.A,
                        speakerName = "A",
                        text = "더미 A 경로 대사"
                    )
                ),
                interactiveOptions = emptyList()
            ),
            ScenarioNode(
                nodeId = "2라운드_B",
                nodeName = "2라운드_B",
                audioDuration = 45,
                autoNextNodeId = null,
                scripts = listOf(
                    ScenarioScript(
                        scriptId = "4",
                        startTimeMs = 86_295L,
                        speakerType = SpeakerType.B,
                        speakerName = "B",
                        text = "더미 B 경로 대사"
                    )
                ),
                interactiveOptions = emptyList()
            )
        )
    )

    val dummyEditorPicks = listOf(
        HomeEditorPickUiModel(
            battleId = 1L,
            thumbnailUrl = "",
            optionATitle = "자유",
            optionBTitle = "평등",
            title = "자유와 평등, 무엇이 먼저인가?",
            summary = "두 가치가 부딪힐 때 우리는 무엇을 먼저 지켜야 할까요?",
            tags = listOf("정치", "철학"),
            viewCountText = "1,234"
        ),
        HomeEditorPickUiModel(
            battleId = 2L,
            thumbnailUrl = "",
            optionATitle = "찬성",
            optionBTitle = "반대",
            title = "AI 그림도 예술인가?",
            summary = "사람이 그리지 않은 그림을 예술이라고 부를 수 있을까요?",
            tags = listOf("기술"),
            viewCountText = "567"
        )
    )

    val dummyTrendingBattles = listOf(
        HomeTrendingBattleUiModel(
            battleId = 3L,
            thumbnailUrl = "",
            title = "거짓말은 언제나 나쁜가?",
            tags = listOf("윤리"),
            audioMinutesText = "5",
            viewCountText = "2,048"
        ),
        HomeTrendingBattleUiModel(
            battleId = 4L,
            thumbnailUrl = "",
            title = "행복은 선택할 수 있는가?",
            tags = emptyList(),
            audioMinutesText = "7",
            viewCountText = "980"
        )
    )

    val dummyBestBattles = listOf(
        HomeBestBattleUiModel(
            battleId = 5L,
            philosopherA = "칸트",
            philosopherB = "밀",
            title = "결과가 좋으면 수단은 상관없는가?",
            tags = listOf("윤리", "철학"),
            audioMinutesText = "6",
            viewCountText = "3,210"
        ),
        HomeBestBattleUiModel(
            battleId = 6L,
            philosopherA = "홉스",
            philosopherB = "루소",
            title = "인간은 본래 선한가?",
            tags = listOf("철학"),
            audioMinutesText = "8",
            viewCountText = "1,876"
        ),
        HomeBestBattleUiModel(
            battleId = 7L,
            philosopherA = "니체",
            philosopherB = "공자",
            title = "도덕은 시대마다 달라지는가?",
            tags = listOf("사회"),
            audioMinutesText = "4",
            viewCountText = "1,102"
        )
    )

    val dummyBestComments = listOf(
        HomeBestCommentUiModel(
            battleId = 5L,
            battleTitle = "결과가 좋으면 수단은 상관없는가?",
            content = "결과만 보면 누구나 수단을 정당화할 수 있어서 위험하다고 생각해요."
        ),
        HomeBestCommentUiModel(
            battleId = 6L,
            battleTitle = "인간은 본래 선한가?",
            content = "환경이 사람을 만든다고 봐요."
        )
    )

    val dummyNewBattles = listOf(
        HomeNewBattleUiModel(
            battleId = 8L,
            title = "기본소득은 필요한가?",
            summary = "모두에게 같은 돈을 주는 것이 공정한지 이야기해 봐요.",
            philosopherA = "롤스",
            optionATitle = "필요하다",
            philosopherAImageUrl = null,
            philosopherB = "노직",
            optionBTitle = "필요 없다",
            philosopherBImageUrl = null,
            tags = listOf("경제"),
            audioMinutesText = "6",
            viewCountText = "432"
        )
    )

    val dummyBattleDetail = BattleDetailUiModel(
        title = "인간의 본성은 선한가, 악한가?",
        summary = "맹자의 성선설과 순자의 성악설, 당신의 선택은?",
        description = "맹자와 순자, 두 철학자의 입장을 듣고 당신의 생각을 골라 보세요.",
        thumbnailUrl = "",
        tags = listOf("철학", "윤리"),
        options = listOf(
            BattleOptionUiModel(
                optionId = 1L,
                title = "성선설",
                representative = "맹자",
                imageUrl = null
            ),
            BattleOptionUiModel(
                optionId = 2L,
                title = "성악설",
                representative = "순자",
                imageUrl = null
            )
        )
    )
}