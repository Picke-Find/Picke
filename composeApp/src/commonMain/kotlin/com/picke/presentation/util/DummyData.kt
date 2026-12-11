package com.picke.presentation.util

import com.picke.domain.feature.scenario.model.SpeakerType
import com.picke.presentation.ui.alarm.model.AlarmCategory
import com.picke.presentation.ui.alarm.model.AlarmDetailCode
import com.picke.presentation.ui.alarm.model.AlarmTarget
import com.picke.presentation.ui.alarm.model.AlarmUiModel
import com.picke.presentation.ui.classroom.classdebate.model.ClassDebateMessageUiModel
import com.picke.presentation.ui.classroom.classdebate.model.ClassDebateSpeaker
import com.picke.presentation.ui.classroom.classdebate.model.ClassDebateStatus
import com.picke.presentation.ui.classroom.classdebate.model.ClassDebateUiModel
import com.picke.presentation.ui.classroom.classmyopinion.model.ClassMyCommentUiModel
import com.picke.presentation.ui.classroom.classmyopinion.model.ClassMyPerspectiveUiModel
import com.picke.presentation.ui.classroom.classresult.model.ClassFeedbackCoverage
import com.picke.presentation.ui.classroom.classresult.model.ClassReportState
import com.picke.presentation.ui.classroom.classresult.model.ClassResultFeedbackItemUiModel
import com.picke.presentation.ui.classroom.classresult.model.ClassResultInsightUiModel
import com.picke.presentation.ui.classroom.classresult.model.ClassResultLimitedUiModel
import com.picke.presentation.ui.classroom.classresult.model.ClassResultReportUiModel
import com.picke.presentation.ui.classroom.classresult.model.ClassResultStanceUiModel
import com.picke.presentation.ui.classroom.classresult.model.ClassResultSummaryUiModel
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteUiModel
import com.picke.presentation.ui.classroom.classmember.model.ClassMemberUiModel
import com.picke.presentation.ui.classroom.model.ClassBattleOptionUiModel
import com.picke.presentation.ui.classroom.model.ClassBattleUiModel
import com.picke.presentation.ui.classroom.myclass.model.MyClassUiModel
import com.picke.presentation.ui.comment.model.CommentUiModel
import com.picke.presentation.ui.explore.model.ExploreUiModel
import com.picke.presentation.ui.home.model.AttendanceDayUiModel
import com.picke.presentation.ui.home.model.AttendanceUiModel
import com.picke.presentation.ui.home.model.HomeBestBattleUiModel
import com.picke.presentation.ui.home.model.HomeBestCommentUiModel
import com.picke.presentation.ui.home.model.HomeEditorPickUiModel
import com.picke.presentation.ui.home.model.HomeNewBattleUiModel
import com.picke.presentation.ui.home.model.HomeTrendingBattleUiModel
import com.picke.presentation.ui.my.contenthistory.model.ContentHistoryUiModel
import com.picke.presentation.ui.my.discussionhistory.model.DiscussionHistoryUiModel
import com.picke.presentation.ui.my.model.MyPageUiModel
import com.picke.presentation.ui.my.model.MyPhilosopherUiModel
import com.picke.presentation.ui.my.model.MyProfileUiModel
import com.picke.presentation.ui.my.noticeevent.model.NoticeEventTab
import com.picke.presentation.ui.my.noticeevent.model.NoticeEventUiModel
import com.picke.presentation.ui.my.noticeevent.noticeeventdetail.model.NoticeEventDetailUiModel
import com.picke.presentation.ui.my.philosophertype.model.FavoriteTopicUiModel
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherCardUiModel
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTrait
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTraitUiModel
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeUiModel
import com.picke.presentation.ui.my.philosophertype.model.PreferenceReportUiModel
import com.picke.presentation.ui.my.point.model.PointCreditType
import com.picke.presentation.ui.my.point.model.PointHistoryUiModel
import com.picke.presentation.ui.my.setting.alarm.model.NotificationSettingsUiModel
import com.picke.presentation.ui.my.ticket.model.ClassTicketStatus
import com.picke.presentation.ui.my.ticket.model.TicketUiModel
import com.picke.presentation.ui.my.ticket.ticketregister.model.TicketPreviewUiModel
import com.picke.presentation.ui.perspective.model.PerspectiveBattleUiModel
import com.picke.presentation.ui.perspective.model.PerspectiveClassSettingUiModel
import com.picke.presentation.ui.perspective.model.PerspectiveUiModel
import com.picke.presentation.ui.perspective.model.PerspectiveVoteOptionUiModel
import com.picke.presentation.ui.scenario.model.ScenarioChoiceUiModel
import com.picke.presentation.ui.scenario.model.ScenarioOptionUiModel
import com.picke.presentation.ui.scenario.model.ScenarioScriptUiModel
import com.picke.presentation.ui.todaybattle.model.TodayBattleOptionUiModel
import com.picke.presentation.ui.todaybattle.model.TodayBattleUiModel
import com.picke.presentation.ui.vote.model.BattleDetailUiModel
import com.picke.presentation.ui.vote.model.BattleOptionUiModel
import com.picke.resources.Res
import com.picke.resources.class_result_next_focus
import com.picke.resources.class_result_next_question
import com.picke.resources.class_result_strength
import kotlinx.datetime.LocalDateTime

object DummyData {

    val dummyVoteOptions = listOf(
        PerspectiveVoteOptionUiModel(
            optionId = 1L,
            title = "선하다",
            imageUrl = null,
            ratio = 59.5f
        ),
        PerspectiveVoteOptionUiModel(
            optionId = 2L,
            title = "대중음악도 동일하게 어쩌구",
            imageUrl = null,
            ratio = 40.5f
        )
    )

    val dummyPerspectiveBattle = PerspectiveBattleUiModel(
        battleTitle = "원가 18만 원 명품은 사기다",
        opinionChanged = true,
        voteOptions = dummyVoteOptions
    )

    val dummyPerspectiveClassSetting = PerspectiveClassSettingUiModel(
        isAiBattle = true,
        isCommentRequired = true,
        isClosed = false
    )

    val dummyPerspectives = listOf(
        PerspectiveUiModel(
            perspectiveId = 1L,
            profileImageUrl = null,
            nickname = "사유하는 라쿤",
            optionTitle = "변기는 변기다",
            content = "제도화가 무서운 건, 사회적 압력이 '선택'을 '의무'로 바꿀 수 있다는 거예요. 네덜란드 사례를 보면 우려가 현실이 되고 있죠. 제도화가 진행될수록 개인의 판단보다 사회의 기준이 앞서게 됩니다.",
            createdAt = "2026-11-30T12:00:00",
            likeCount = 1340,
            commentCount = 23,
            isLiked = false,
            isMine = false
        ),
        PerspectiveUiModel(
            perspectiveId = 2L,
            profileImageUrl = null,
            nickname = "사색하는 사슴",
            optionTitle = "예술이다",
            content = "네덜란드 사례를 일반화하기엔 무리가 있지 않나요?",
            createdAt = "2026-11-29T09:30:00",
            likeCount = 12,
            commentCount = 0,
            isLiked = true,
            isMine = true
        )
    )

    val dummyComments = listOf(
        CommentUiModel(
            commentId = 1L,
            profileImageUrl = null,
            nickname = "사색하는 사슴",
            stance = "변기는 변기다",
            content = "네덜란드 사례를 일반화하기엔 무리가 있지 않나요? 한국의 사회문화적 맥락은 다릅니다.",
            createdAt = "2026-11-30T12:02:00",
            likeCount = 1340,
            isLiked = false,
            isMine = false
        ),
        CommentUiModel(
            commentId = 2L,
            profileImageUrl = null,
            nickname = "사유하는 라쿤",
            stance = null,
            content = "맥락이 달라도 압력이 생기는 구조는 같다고 봐요.",
            createdAt = "2026-11-30T12:05:00",
            likeCount = 3,
            isLiked = true,
            isMine = true
        )
    )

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
            optionTitle = "수단도 중요하다",
            content = "결과만 보면 누구나 수단을 정당화할 수 있어서 위험하다고 생각해요."
        ),
        HomeBestCommentUiModel(
            battleId = 6L,
            battleTitle = "인간은 본래 선한가?",
            optionTitle = "본래 선하다",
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

    val dummyAttendance = AttendanceUiModel(
        consecutiveDays = 4,
        isStreakAchieved = false,
        earnedPoints = 5,
        streakRewardPoints = 7,
        days = listOf(
            AttendanceDayUiModel.Attended(points = 5),
            AttendanceDayUiModel.Attended(points = 5),
            AttendanceDayUiModel.Attended(points = 5),
            AttendanceDayUiModel.Attended(points = 5),
            AttendanceDayUiModel.Upcoming,
            AttendanceDayUiModel.Upcoming,
            AttendanceDayUiModel.Reward
        )
    )

    val dummyAttendanceMissed = AttendanceUiModel(
        consecutiveDays = 1,
        isStreakAchieved = false,
        earnedPoints = 5,
        streakRewardPoints = 7,
        days = listOf(
            AttendanceDayUiModel.Attended(points = 5),
            AttendanceDayUiModel.Missed,
            AttendanceDayUiModel.Attended(points = 5),
            AttendanceDayUiModel.Upcoming,
            AttendanceDayUiModel.Upcoming,
            AttendanceDayUiModel.Upcoming,
            AttendanceDayUiModel.Upcoming
        )
    )

    val dummyAttendanceAchieved = AttendanceUiModel(
        consecutiveDays = 7,
        isStreakAchieved = true,
        earnedPoints = 5,
        streakRewardPoints = 7,
        days = listOf(
            AttendanceDayUiModel.Attended(points = 5),
            AttendanceDayUiModel.Attended(points = 5),
            AttendanceDayUiModel.Attended(points = 5),
            AttendanceDayUiModel.Attended(points = 5),
            AttendanceDayUiModel.Attended(points = 5),
            AttendanceDayUiModel.Attended(points = 5),
            AttendanceDayUiModel.Attended(points = 5)
        )
    )

    val dummyExploreBattles = listOf(
        ExploreUiModel(
            battleId = 9L,
            thumbnailUrl = "",
            title = "안락사, 허용해야 할까?",
            summary = "삶의 끝을 스스로 정할 권리와 생명의 존엄 사이에서 두 철학자가 맞붙습니다.",
            tags = listOf("철학"),
            audioMinutesText = "5",
            viewCountText = "1,234"
        ),
        ExploreUiModel(
            battleId = 10L,
            thumbnailUrl = "",
            title = "AI가 만든 그림도 예술일까?",
            summary = "창작의 주체는 누구인지 이야기해 봐요.",
            tags = listOf("예술"),
            audioMinutesText = "7",
            viewCountText = "987"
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

    val dummyTodayBattle = TodayBattleUiModel(
        battleId = 1L,
        title = "안락사 도입, 당신의 생각은?",
        summary = "인간에게 품위 있는 죽음을 선택할 권리가 있을까요?",
        thumbnailUrl = null,
        audioDuration = 270,
        tags = listOf("과학"),
        options = listOf(
            TodayBattleOptionUiModel(
                optionId = 1L,
                title = "찬성한다",
                representative = "피터 싱어",
                stance = "고통을 끝낼 권리는 본인에게 있다"
            ),
            TodayBattleOptionUiModel(
                optionId = 2L,
                title = "반대한다",
                representative = "칸트",
                stance = "생명은 수단이 될 수 없다"
            )
        )
    )

    val dummyMyPhilosopher = MyPhilosopherUiModel(
        philosopherLabel = "칸트형",
        imageUrl = ""
    )

    val dummyMyPage = MyPageUiModel(
        profile = MyProfileUiModel(
            userTag = "picke123",
            nickname = "닉네임",
            characterImageUrl = ""
        ),
        philosopher = dummyMyPhilosopher,
        currentPoint = 240
    )

    val dummyPhilosopherType = PhilosopherTypeUiModel(
        myPhilosopher = PhilosopherCardUiModel(
            philosopherLabel = "칸트",
            description = "옳고 그름의 기준을 지키며 원칙에 따라 판단해요.",
            keywordTags = listOf("원칙주의", "이성", "의무"),
            imageUrl = ""
        ),
        bestMatch = PhilosopherCardUiModel(
            philosopherLabel = "공자",
            description = "관계와 예의를 중시해요.",
            keywordTags = listOf("관계", "예의"),
            imageUrl = ""
        ),
        worstMatch = PhilosopherCardUiModel(
            philosopherLabel = "니체",
            description = "기존 가치를 의심하고 새로 만들어요.",
            keywordTags = listOf("변화", "개인"),
            imageUrl = ""
        ),
        traits = listOf(
            PhilosopherTraitUiModel(trait = PhilosopherTrait.PRINCIPLE, score = 92),
            PhilosopherTraitUiModel(trait = PhilosopherTrait.REASON, score = 85),
            PhilosopherTraitUiModel(trait = PhilosopherTrait.INDIVIDUAL, score = 45),
            PhilosopherTraitUiModel(trait = PhilosopherTrait.CHANGE, score = 45),
            PhilosopherTraitUiModel(trait = PhilosopherTrait.INNER, score = 88),
            PhilosopherTraitUiModel(trait = PhilosopherTrait.IDEAL, score = 72)
        ),
        preferenceReport = PreferenceReportUiModel(
            totalParticipation = 24,
            opinionChanges = 3,
            battleWinRate = 62,
            favoriteTopics = listOf(
                FavoriteTopicUiModel(rank = 1, tagName = "철학", participationCount = 12),
                FavoriteTopicUiModel(rank = 2, tagName = "윤리", participationCount = 8),
                FavoriteTopicUiModel(rank = 3, tagName = "사회", participationCount = 4)
            )
        )
    )

    val dummyNotificationSettings = NotificationSettingsUiModel(
        newBattleEnabled = true,
        battleResultEnabled = true,
        commentReplyEnabled = false,
        newCommentEnabled = true,
        contentLikeEnabled = false,
        marketingEventEnabled = false
    )

    val dummyPointHistories = listOf(
        PointHistoryUiModel(
            creditType = PointCreditType.BATTLE_ENTRY,
            amount = 5,
            isEarned = false,
            dateText = "2026.04.10"
        ),
        PointHistoryUiModel(
            creditType = PointCreditType.BEST_COMMENT,
            amount = 15,
            isEarned = true,
            dateText = "2026.04.09"
        ),
        PointHistoryUiModel(
            creditType = PointCreditType.TODAY_CREDIT,
            amount = 5,
            isEarned = true,
            dateText = "2026.04.08"
        )
    )

    val dummyDiscussionHistories = listOf(
        DiscussionHistoryUiModel(
            battleId = 1L,
            category = "철학",
            title = "안락사 도입, 찬성 vs 반대",
            summary = "삶의 끝을 스스로 정할 권리가 있는지, 생명을 지켜야 할 사회의 책임이 먼저인지 이야기합니다.",
            dateText = "2026.03.11"
        ),
        DiscussionHistoryUiModel(
            battleId = 2L,
            category = null,
            title = "인공지능이 쓴 글도 창작물일까",
            summary = null,
            dateText = "2026.03.09"
        )
    )

    val dummyContentHistories = listOf(
        ContentHistoryUiModel(
            perspectiveId = 1L,
            profileImageUrl = null,
            nickname = "생각하는 올빼미",
            optionTitle = "찬성",
            content = "스스로 삶의 끝을 정할 권리도 존중받아야 한다고 생각해요. 다만 충분한 상담과 절차가 먼저 갖춰져야 합니다.",
            likeCount = 12,
            createdAt = "2026-11-30T12:00:00"
        ),
        ContentHistoryUiModel(
            perspectiveId = 2L,
            profileImageUrl = null,
            nickname = "조용한 고양이",
            optionTitle = null,
            content = "창작의 기준이 사람의 의도에 있다면 도구가 무엇이든 상관없지 않을까요?",
            likeCount = 0,
            createdAt = "2026-11-29T09:30:00"
        )
    )

    val dummyTicket = TicketUiModel(
        status = ClassTicketStatus.ACTIVE,
        maxMemberCount = 30,
        startDateText = "2026.05.01",
        endDateText = "2026.10.31"
    )

    val dummyTicketPreview = TicketPreviewUiModel(
        maxMemberCount = 30,
        usageLabel = "6개월"
    )

    val dummyAlarms = listOf(
        AlarmUiModel(
            notificationId = 1L,
            category = AlarmCategory.CONTENT,
            detailCode = AlarmDetailCode.NEW_BATTLE,
            title = "새로운 배틀이 시작되었어요!",
            body = "“AI가 만든 그림도 예술인가?”에 지금 참여해보세요!",
            target = AlarmTarget.Battle(battleId = 100L),
            isRead = false,
            createdAt = "2026-03-01T10:00:00"
        ),
        AlarmUiModel(
            notificationId = 2L,
            category = AlarmCategory.CONTENT,
            detailCode = AlarmDetailCode.NEW_COMMENT,
            title = "내 관점에 새 댓글이 달렸어요",
            body = "저도 비슷한 생각이에요. 다만 기준을 어디에 두느냐가 중요할 것 같아요.",
            target = AlarmTarget.Comment(perspectiveId = 10L, commentId = 100L),
            isRead = true,
            createdAt = "2026-02-28T18:30:00"
        ),
        AlarmUiModel(
            notificationId = 3L,
            category = AlarmCategory.NOTICE,
            detailCode = AlarmDetailCode.POLICY_CHANGE,
            title = "픽케 서비스 이용약관 개정 안내",
            body = null,
            target = AlarmTarget.NoticeEventDetail,
            isRead = true,
            createdAt = "2026-02-14T09:00:00"
        )
    )

    val dummyNoticeEvents = listOf(
        NoticeEventUiModel(
            notificationId = 1L,
            type = NoticeEventTab.NOTICE,
            title = "픽케 서비스 이용약관 개정 안내",
            createdAt = "2026-03-01T10:00:00"
        ),
        NoticeEventUiModel(
            notificationId = 2L,
            type = NoticeEventTab.NOTICE,
            title = "설 연휴 고객센터 운영 안내",
            createdAt = "2026-02-14T09:00:00"
        ),
        NoticeEventUiModel(
            notificationId = 3L,
            type = NoticeEventTab.EVENT,
            title = "출석 체크 이벤트: 7일 연속 출석하면 포인트 2배",
            createdAt = "2026-02-01T12:00:00"
        )
    )

    val dummyNoticeEventDetail = NoticeEventDetailUiModel(
        title = "픽케 서비스 이용약관 개정 안내",
        body = "안녕하세요, 픽케입니다.\n\n2026년 3월 15일부터 서비스 이용약관이 일부 개정됩니다. 주요 변경 사항은 포인트 적립 기준과 배틀 제안 운영 정책입니다.\n\n자세한 내용은 마이 > 설정 > 이용약관에서 확인해 주세요.",
        createdAt = "2026-03-01T10:00:00"
    )

    val dummyMyClasses = listOf(
        MyClassUiModel(
            id = 1L,
            title = "1학년 3반 사회 토론",
            topic = "촉법소년 연령을 낮춰야 할까?",
            isInProgress = true,
            activeMemberCount = 32,
            deadline = LocalDateTime(year = 2026, month = 11, day = 23, hour = 20, minute = 0),
            isOwner = true
        ),
        MyClassUiModel(
            id = 2L,
            title = "윤리와 사상 토론 클래스",
            topic = "인간은 본래 선한가?",
            isInProgress = true,
            activeMemberCount = 13,
            deadline = LocalDateTime(year = 2026, month = 10, day = 11, hour = 23, minute = 59),
            isOwner = false
        ),
        MyClassUiModel(
            id = 3L,
            title = "주간 독서토론 모임",
            topic = "무지는 죄인가?",
            isInProgress = false,
            activeMemberCount = 4,
            deadline = LocalDateTime(year = 2026, month = 9, day = 23, hour = 18, minute = 0),
            isOwner = false
        )
    )

    const val dummyClassCode = "PK7M2Q"

    val dummyClassMembers = listOf(
        ClassMemberUiModel(
            memberId = 1L,
            name = "김선생",
            imageUrl = null,
            isOperator = true,
            isMe = false,
            isParticipating = true
        ),
        ClassMemberUiModel(
            memberId = 2L,
            name = "생각하는 올빼미",
            imageUrl = null,
            isOperator = false,
            isMe = true,
            isParticipating = true
        ),
        ClassMemberUiModel(
            memberId = 3L,
            name = "논리적인 여우",
            imageUrl = null,
            isOperator = false,
            isMe = false,
            isParticipating = true
        )
    )

    val dummyClassDeadline = LocalDateTime(year = 2026, month = 12, day = 31, hour = 18, minute = 0)

    val dummyClassBattles = listOf(
        ClassBattleUiModel(
            battleId = 101L,
            tag = "사회",
            title = "촉법소년 연령을 낮춰야 할까?",
            description = "날로 잔혹해지는 청소년 범죄, 당신은 강력한 처벌을 원하십니까, 아니면 기회와 교정을 원하십니까?",
            durationMinutes = 5,
            thumbnailUrl = null,
            isAiQuestion = false,
            options = listOf(
                ClassBattleOptionUiModel(
                    title = "낮춰야 한다",
                    representative = "제러미 벤담",
                    imageUrl = null
                ),
                ClassBattleOptionUiModel(
                    title = "유지해야 한다",
                    representative = "장 자크 루소",
                    imageUrl = null
                )
            ),
            candidateId = null
        )
    )

    val dummyClassVote = ClassVoteUiModel(
        battleId = 1L,
        className = dummyMyClasses.first().title,
        deadline = dummyClassDeadline,
        isAiBattle = false,
        battleDetail = dummyBattleDetail
    )

    const val dummyClassDebateTitle = "AI가 그린 그림도 예술일까?"

    val dummyClassDebate = ClassDebateUiModel(
        round = 1,
        status = ClassDebateStatus.WAITING_USER,
        canReply = true,
        canRetry = false,
        myChoice = "예술이다",
        opponentName = "플라톤",
        opponentImageUrl = null,
        messages = listOf(
            ClassDebateMessageUiModel(
                messageId = 1L,
                speaker = ClassDebateSpeaker.AI,
                bubbles = listOf(
                    "예술은 그것을 만든 이의 영혼이 담길 때 비로소 예술이 됩니다.",
                    "명령어를 받아 그림을 만드는 기계에게 영혼이 있다고 말할 수 있을까요?"
                )
            )
        ),
        replyMinLength = 50,
        replyMaxLength = 500
    )

    val dummyClassDebateMyMessage = ClassDebateMessageUiModel(
        messageId = 2L,
        speaker = ClassDebateSpeaker.USER,
        bubbles = listOf(
            "그림을 고르고 다듬는 사람의 의도가 담긴다면 도구가 AI여도 예술이라고 생각해요. 사진기가 나왔을 때도 같은 논쟁이 있었잖아요."
        )
    )

    val dummyClassDebateReply = ClassDebateMessageUiModel(
        messageId = 3L,
        speaker = ClassDebateSpeaker.AI,
        bubbles = listOf(
            "사진은 그래도 사람이 직접 순간을 골랐습니다.",
            "AI의 그림에서 사람이 고른 것은 결과뿐이라면, 그 과정 없이도 예술이라 할 수 있을까요?"
        )
    )

    val dummyClassResultSummary = ClassResultSummaryUiModel(
        memberCount = 32,
        participatedCount = 28,
        commentedCount = 24,
        stances = listOf(
            ClassResultStanceUiModel(label = "낮춰야 한다", count = 18),
            ClassResultStanceUiModel(label = "교정이 우선이다", count = 10)
        )
    )

    val dummyClassResultInsight = ClassResultInsightUiModel(
        state = ClassReportState.SUCCEEDED,
        insightText = "처음에는 처벌을 강화해야 한다는 의견이 많았지만, 대화 후에는 교정과 보호를 함께 봐야 한다는 의견이 늘어났어요.",
        isRetryable = false,
        bestComment = "처벌만 강화하면 아이들이 다시 사회로 돌아올 길이 더 좁아진다고 생각해요.",
        mostDebatedComment = "피해자의 고통을 생각하면 나이와 상관없이 책임을 지게 해야 한다고 생각해요."
    )

    val dummyClassResultReport = ClassResultReportUiModel(
        state = ClassReportState.SUCCEEDED,
        isRetryable = false,
        preVoteStance = "낮춰야 한다",
        postVoteStance = "교정이 우선이다",
        perspectiveCount = 2,
        commentCount = 3,
        judgmentBasis = "처음에는 처벌의 효과를 기준으로 판단했지만, 토론 뒤에는 다시 사회로 돌아올 기회를 더 중요하게 봤어요.",
        feedbackItems = listOf(
            ClassResultFeedbackItemUiModel(
                titleRes = Res.string.class_result_strength,
                content = "상대 입장의 근거를 먼저 정리한 뒤 내 생각을 덧붙여 대화가 이어지게 했어요."
            ),
            ClassResultFeedbackItemUiModel(
                titleRes = Res.string.class_result_next_focus,
                content = "피해자의 입장에서 교정 중심 제도가 어떻게 보일지도 함께 생각해 보세요."
            ),
            ClassResultFeedbackItemUiModel(
                titleRes = Res.string.class_result_next_question,
                content = "처벌과 교정이 함께 이루어지려면 어떤 조건이 필요할까요?"
            )
        ),
        coverage = ClassFeedbackCoverage.FULL,
        limited = null
    )

    val dummyClassResultLimited = ClassResultLimitedUiModel(
        headline = "작성된 의견이 없어요.",
        message = "배틀에 참여했지만 작성된 의견이 없어 사고 과정 분석을 제공하지 않습니다.",
        notice = "참여 여부와 투표 결과는 확인할 수 있습니다."
    )

    val dummyClassMyPerspectives = listOf(
        ClassMyPerspectiveUiModel(
            perspectiveId = 1L,
            optionTitle = "교정이 우선이다",
            content = "어린 나이에 저지른 잘못은 처벌보다 다시 사회로 돌아올 기회를 주는 교정이 더 효과적이라고 생각해요.",
            likeCount = 12,
            commentCount = 3
        ),
        ClassMyPerspectiveUiModel(
            perspectiveId = 2L,
            optionTitle = "교정이 우선이다",
            content = "처벌만 강해지면 같은 잘못을 반복하지 않게 하는 방법은 오히려 줄어들 수 있어요.",
            likeCount = 4,
            commentCount = 0
        )
    )

    val dummyClassMyComments = listOf(
        ClassMyCommentUiModel(
            commentId = 1L,
            perspectiveTitle = "낮춰야 한다",
            content = "피해자 입장에서는 처벌이 약하다고 느낄 수 있다는 점도 함께 봐야 할 것 같아요."
        ),
        ClassMyCommentUiModel(
            commentId = 2L,
            perspectiveTitle = "교정이 우선이다",
            content = "교정 프로그램이 실제로 재범을 줄였다는 사례가 있으면 더 설득력 있을 것 같아요."
        ),
        ClassMyCommentUiModel(
            commentId = 3L,
            perspectiveTitle = "낮춰야 한다",
            content = "나이 기준을 낮추면 어떤 범죄까지 처벌 대상이 되는지 궁금해요."
        )
    )
}