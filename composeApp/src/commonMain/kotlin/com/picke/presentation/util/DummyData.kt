package com.picke.presentation.util

import com.picke.domain.feature.scenario.model.SpeakerType
import com.picke.presentation.ui.home.model.HomeBestBattleUiModel
import com.picke.presentation.ui.home.model.HomeBestCommentUiModel
import com.picke.presentation.ui.home.model.HomeEditorPickUiModel
import com.picke.presentation.ui.home.model.HomeNewBattleUiModel
import com.picke.presentation.ui.home.model.HomeTrendingBattleUiModel
import com.picke.presentation.ui.scenario.model.ScenarioChoiceUiModel
import com.picke.presentation.ui.scenario.model.ScenarioOptionUiModel
import com.picke.presentation.ui.scenario.model.ScenarioScriptUiModel
import com.picke.presentation.ui.vote.model.BattleDetailUiModel
import com.picke.presentation.ui.vote.model.BattleOptionUiModel

private const val DUMMY_PERSPECTIVE_CONTENT_COUNT = 20

object DummyData {

    val dummyPerspectiveContents =
        List(DUMMY_PERSPECTIVE_CONTENT_COUNT) { index -> "더미 댓글 ${index + 1}" }

    val dummyScripts = listOf(
        ScenarioScriptUiModel(
            scriptId = "1",
            startTimeMs = 0L,
            speakerType = SpeakerType.NARRATOR,
            speakerName = null,
            displayText = "지금부터 '평생 한 가지 음식만 먹어야 한다면?'을 주제로 배틀을 시작하겠습니다."
        ),
        ScenarioScriptUiModel(
            scriptId = "2",
            startTimeMs = 4_500L,
            speakerType = SpeakerType.A,
            speakerName = "윤기좔좔 짜장파",
            displayText = "당연히 짜장면 아닌가요? 달콤하고 짭짤한 춘장 소스는 매일 먹어도 안 질립니다."
        ),
        ScenarioScriptUiModel(
            scriptId = "3",
            startTimeMs = 11_000L,
            speakerType = SpeakerType.B,
            speakerName = "얼큰국물 짬뽕파",
            displayText = "비 오는 날 짜장면 드실 겁니까? 짬뽕의 얼큰한 국물과 불맛은 절대 포기할 수 없죠."
        ),
        ScenarioScriptUiModel(
            scriptId = "4",
            startTimeMs = 17_500L,
            speakerType = SpeakerType.A,
            speakerName = "윤기좔좔 짜장파",
            displayText = "짬뽕은 먹고 나면 옷에 국물이 튀어서 불편하기만 합니다."
        )
    )

    val dummyPastChoice = ScenarioChoiceUiModel(
        scriptIndex = 3,
        options = listOf(
            ScenarioOptionUiModel(
                optionId = 1L,
                label = "짜장면 측 반론 듣기",
                nextNodeId = "2"
            ),
            ScenarioOptionUiModel(
                optionId = 2L,
                label = "짬뽕 측 반론 듣기",
                nextNodeId = "3"
            )
        ),
        selectedOptionId = 2L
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