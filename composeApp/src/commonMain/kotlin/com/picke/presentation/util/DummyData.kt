package com.picke.presentation.util

import com.picke.config.AppConfig
import com.picke.domain.feature.scenario.model.ScenarioBoard
import com.picke.domain.feature.scenario.model.ScenarioNode
import com.picke.domain.feature.scenario.model.ScenarioOption
import com.picke.domain.feature.scenario.model.ScenarioScript
import com.picke.domain.feature.scenario.model.SpeakerType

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
}