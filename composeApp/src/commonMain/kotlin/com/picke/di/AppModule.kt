package com.picke.di

import com.picke.config.AppConfig
import com.picke.data.di.dataModule
import com.picke.domain.common.local.CheckNotificationPermissionAskedUseCase
import com.picke.domain.common.local.CheckRefreshToken
import com.picke.domain.common.local.CheckTermsAgreedUseCase
import com.picke.domain.common.local.ClearAllPreferencesUseCase
import com.picke.domain.common.local.GetFcmTokenUseCase
import com.picke.domain.common.local.GetLastAttendanceDateUseCase
import com.picke.domain.common.local.GetLastAttendanceSheetShownDateUseCase
import com.picke.domain.common.local.GetLoginProviderUseCase
import com.picke.domain.common.local.GetUserStatusUseCase
import com.picke.domain.common.local.GetUserTagUseCase
import com.picke.domain.common.local.LocalPreferencesUseCases
import com.picke.domain.common.local.SaveFcmTokenUseCase
import com.picke.domain.common.local.SaveLastAttendanceDateUseCase
import com.picke.domain.common.local.SaveLastAttendanceSheetShownDateUseCase
import com.picke.domain.common.local.SaveLoginProviderUseCase
import com.picke.domain.common.local.SaveNotificationPermissionAskedUseCase
import com.picke.domain.common.local.SaveTermsAgreedUseCase
import com.picke.domain.common.local.SaveUserStatusUseCase
import com.picke.domain.common.local.SaveUserTagUseCase
import com.picke.domain.feature.alarm.usecase.GetAlarmDetailUseCase
import com.picke.domain.feature.alarm.usecase.GetAlarmsUseCase
import com.picke.domain.feature.alarm.usecase.GetUnreadAlarmStatusUseCase
import com.picke.domain.feature.alarm.usecase.ReadAlarmUseCase
import com.picke.domain.feature.alarm.usecase.ReadAllAlarmsUseCase
import com.picke.domain.feature.attendance.usecase.CheckAttendanceUseCase
import com.picke.domain.feature.attendance.usecase.GetWeeklyAttendanceUseCase
import com.picke.domain.feature.auth.usecase.LoginUseCase
import com.picke.domain.feature.auth.usecase.LogoutUseCase
import com.picke.domain.feature.auth.usecase.RefreshAccessTokenUseCase
import com.picke.domain.feature.auth.usecase.WithdrawUseCase
import com.picke.domain.feature.battle.usecase.GetBattleDetailUseCase
import com.picke.domain.feature.battle.usecase.GetBattleStatusUseCase
import com.picke.domain.feature.battleproposal.usecase.SubmitBattleProposalUseCase
import com.picke.domain.feature.classroom.usecase.CompleteClassTtsUseCase
import com.picke.domain.feature.classroom.usecase.CreateClassTopicDraftUseCase
import com.picke.domain.feature.classroom.usecase.CreateClassUseCase
import com.picke.domain.feature.classroom.usecase.DeleteClassUseCase
import com.picke.domain.feature.classroom.usecase.GetClassBattleRecommendationsUseCase
import com.picke.domain.feature.classroom.usecase.GetClassBattleUseCase
import com.picke.domain.feature.classroom.usecase.GetClassDebateUseCase
import com.picke.domain.feature.classroom.usecase.GetClassDetailUseCase
import com.picke.domain.feature.classroom.usecase.GetClassMembersUseCase
import com.picke.domain.feature.classroom.usecase.GetClassResultInsightUseCase
import com.picke.domain.feature.classroom.usecase.GetClassResultMyActivityUseCase
import com.picke.domain.feature.classroom.usecase.GetClassResultMyReportUseCase
import com.picke.domain.feature.classroom.usecase.GetClassResultUseCase
import com.picke.domain.feature.classroom.usecase.GetMyClassTicketUseCase
import com.picke.domain.feature.classroom.usecase.GetMyClassesUseCase
import com.picke.domain.feature.classroom.usecase.JoinClassUseCase
import com.picke.domain.feature.classroom.usecase.LeaveClassUseCase
import com.picke.domain.feature.classroom.usecase.PreviewClassJoinUseCase
import com.picke.domain.feature.classroom.usecase.PreviewClassTicketUseCase
import com.picke.domain.feature.classroom.usecase.RegisterClassTicketUseCase
import com.picke.domain.feature.classroom.usecase.RemoveMemberUseCase
import com.picke.domain.feature.classroom.usecase.RetryClassDebateUseCase
import com.picke.domain.feature.classroom.usecase.RetryClassResultInsightUseCase
import com.picke.domain.feature.classroom.usecase.RetryClassResultMyReportUseCase
import com.picke.domain.feature.classroom.usecase.SelectClassTopicCandidateUseCase
import com.picke.domain.feature.classroom.usecase.StartClassDebateUseCase
import com.picke.domain.feature.classroom.usecase.SubmitClassDebateReplyUseCase
import com.picke.domain.feature.classroom.usecase.SubmitClassMidVoteUseCase
import com.picke.domain.feature.classroom.usecase.SubmitClassPostVoteUseCase
import com.picke.domain.feature.classroom.usecase.SubmitClassPreVoteUseCase
import com.picke.domain.feature.classroom.usecase.SuggestClassTopicsUseCase
import com.picke.domain.feature.classroom.usecase.UpdateClassUseCase
import com.picke.domain.feature.classroom.usecase.UpdateMyDisplayNameUseCase
import com.picke.domain.feature.comment.usecase.CreateCommentUseCase
import com.picke.domain.feature.comment.usecase.DeleteCommentUseCase
import com.picke.domain.feature.comment.usecase.LoadCommentsUseCase
import com.picke.domain.feature.comment.usecase.ReportCommentUseCase
import com.picke.domain.feature.comment.usecase.ToggleCommentLikeUseCase
import com.picke.domain.feature.comment.usecase.UpdateCommentUseCase
import com.picke.domain.feature.device.usecase.RegisterDeviceUseCase
import com.picke.domain.feature.explore.usecase.SearchBattlesUseCase
import com.picke.domain.feature.home.usecase.FetchHomeDataUseCase
import com.picke.domain.feature.home.usecase.HomeUseCases
import com.picke.domain.feature.mypage.usecase.GetContentHistoryUseCase
import com.picke.domain.feature.mypage.usecase.GetDiscussionHistoryUseCase
import com.picke.domain.feature.mypage.usecase.GetMyPageInfoUseCase
import com.picke.domain.feature.mypage.usecase.GetNotificationSettingsUseCase
import com.picke.domain.feature.mypage.usecase.GetPhilosopherTypeUseCase
import com.picke.domain.feature.mypage.usecase.GetPointHistoryUseCase
import com.picke.domain.feature.mypage.usecase.UpdateNotificationSettingsUseCase
import com.picke.domain.feature.perspective.usecase.CreatePerspectiveUseCase
import com.picke.domain.feature.perspective.usecase.DeletePerspectiveUseCase
import com.picke.domain.feature.perspective.usecase.GetMyPerspectivesUseCase
import com.picke.domain.feature.perspective.usecase.GetWeeklyBestPerspectivesUseCase
import com.picke.domain.feature.perspective.usecase.LoadMainPerspectiveUseCase
import com.picke.domain.feature.perspective.usecase.LoadPerspectivesUseCase
import com.picke.domain.feature.perspective.usecase.ReportPerspectiveUseCase
import com.picke.domain.feature.perspective.usecase.TogglePerspectiveLikeUseCase
import com.picke.domain.feature.perspective.usecase.UpdatePerspectiveUseCase
import com.picke.domain.feature.scenario.usecase.FetchBattleScenarioUseCase
import com.picke.domain.feature.scenario.usecase.ScenarioUseCases
import com.picke.domain.feature.share.usecase.GetPhilosopherTypeShareKeyUseCase
import com.picke.domain.feature.share.usecase.GetSharedPhilosopherTypeUseCase
import com.picke.domain.feature.todaybattle.usecase.FetchTodayBattlesUseCase
import com.picke.domain.feature.vote.usecase.GetMyVoteHistoryUseCase
import com.picke.domain.feature.vote.usecase.GetVoteStatsUseCase
import com.picke.domain.feature.vote.usecase.SubmitVoteUseCase
import com.picke.presentation.AppViewModel
import com.picke.presentation.audio.AudioPlayer
import com.picke.presentation.notification.NotificationPermissionChecker
import com.picke.presentation.share.ContentSharer
import com.picke.presentation.ui.alarm.AlarmChangeBus
import com.picke.presentation.ui.alarm.AlarmViewModel
import com.picke.presentation.ui.battleentry.BattleRoutingViewModel
import com.picke.presentation.ui.classroom.ClassChangeBus
import com.picke.presentation.ui.classroom.ClassViewModel
import com.picke.presentation.ui.classroom.classbattlepreview.ClassBattlePreviewViewModel
import com.picke.presentation.ui.classroom.classcreate.ClassCreateViewModel
import com.picke.presentation.ui.classroom.classdebate.ClassDebateViewModel
import com.picke.presentation.ui.classroom.classdetail.ClassDetailViewModel
import com.picke.presentation.ui.classroom.classedit.ClassEditViewModel
import com.picke.presentation.ui.classroom.classjoin.ClassJoinViewModel
import com.picke.presentation.ui.classroom.classmember.ClassMemberViewModel
import com.picke.presentation.ui.classroom.classmyopinion.ClassMyOpinionViewModel
import com.picke.presentation.ui.classroom.classresult.ClassResultViewModel
import com.picke.presentation.ui.classroom.classshare.ClassShareViewModel
import com.picke.presentation.ui.classroom.classvote.ClassVoteViewModel
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteType
import com.picke.presentation.ui.classroom.myclass.MyClassViewModel
import com.picke.presentation.ui.comment.CommentViewModel
import com.picke.presentation.ui.explore.ExploreViewModel
import com.picke.presentation.ui.home.HomeViewModel
import com.picke.presentation.ui.login.LoginViewModel
import com.picke.presentation.ui.my.MyViewModel
import com.picke.presentation.ui.my.battleproposal.BattleProposalViewModel
import com.picke.presentation.ui.my.contenthistory.ContentHistoryViewModel
import com.picke.presentation.ui.my.discussionhistory.DiscussionHistoryViewModel
import com.picke.presentation.ui.my.noticeevent.NoticeEventViewModel
import com.picke.presentation.ui.my.noticeevent.noticeeventdetail.NoticeEventDetailViewModel
import com.picke.presentation.ui.my.philosophertype.PhilosopherTypeViewModel
import com.picke.presentation.ui.my.point.PointViewModel
import com.picke.presentation.ui.my.setting.SettingViewModel
import com.picke.presentation.ui.my.setting.alarm.SettingAlarmViewModel
import com.picke.presentation.ui.my.setting.withdraw.WithdrawViewModel
import com.picke.presentation.ui.my.ticket.TicketViewModel
import com.picke.presentation.ui.my.ticket.ticketregister.TicketRegisterViewModel
import com.picke.presentation.ui.my.ticket.ticketregistercomplete.TicketRegisterCompleteViewModel
import com.picke.presentation.ui.perspective.PerspectiveChangeBus
import com.picke.presentation.ui.perspective.PerspectiveViewModel
import com.picke.presentation.ui.scenario.ScenarioViewModel
import com.picke.presentation.ui.sharedphilosophertype.SharedPhilosopherTypeViewModel
import com.picke.presentation.ui.todaybattle.TodayBattleViewModel
import com.picke.presentation.ui.vote.VoteViewModel
import com.picke.presentation.ui.vote.model.VoteType
import com.picke.presentation.util.logDebug
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

private const val HTTP_LOG_TAG = "PickeHttp"

private val useCaseModule = module {
    factory {
        LocalPreferencesUseCases(
            checkRefreshToken = CheckRefreshToken(get()),
            saveUserStatus = SaveUserStatusUseCase(get()),
            getUserStatus = GetUserStatusUseCase(get()),
            saveUserTag = SaveUserTagUseCase(get()),
            getUserTag = GetUserTagUseCase(get()),
            saveLoginProvider = SaveLoginProviderUseCase(get()),
            getLoginProvider = GetLoginProviderUseCase(get()),
            saveFcmToken = SaveFcmTokenUseCase(get()),
            getFcmToken = GetFcmTokenUseCase(get()),
            saveTermsAgreed = SaveTermsAgreedUseCase(get()),
            checkTermsAgreed = CheckTermsAgreedUseCase(get()),
            saveNotificationPermissionAsked = SaveNotificationPermissionAskedUseCase(get()),
            checkNotificationPermissionAsked = CheckNotificationPermissionAskedUseCase(get()),
            saveLastAttendanceDate = SaveLastAttendanceDateUseCase(get()),
            getLastAttendanceDate = GetLastAttendanceDateUseCase(get()),
            saveLastAttendanceSheetShownDate = SaveLastAttendanceSheetShownDateUseCase(get()),
            getLastAttendanceSheetShownDate = GetLastAttendanceSheetShownDateUseCase(get()),
            clearAll = ClearAllPreferencesUseCase(get())
        )
    }
    factory { CheckRefreshToken(get()) }
    factory { SaveNotificationPermissionAskedUseCase(get()) }
    factory { CheckNotificationPermissionAskedUseCase(get()) }
    factory { SaveFcmTokenUseCase(get()) }
    factory { GetFcmTokenUseCase(get()) }
    factory { LoginUseCase(get()) }
    factory { RefreshAccessTokenUseCase(get()) }
    factory { LogoutUseCase(get(), get()) }
    factory { RegisterDeviceUseCase(get()) }
    factory { WithdrawUseCase(get()) }
    factory { HomeUseCases(fetchHomeDataUseCase = FetchHomeDataUseCase(get())) }
    factory { LoadPerspectivesUseCase(get()) }
    factory { GetMyPerspectivesUseCase(get()) }
    factory { LoadMainPerspectiveUseCase(get()) }
    factory { GetWeeklyBestPerspectivesUseCase(get()) }
    factory { CreatePerspectiveUseCase(get()) }
    factory { UpdatePerspectiveUseCase(get()) }
    factory { DeletePerspectiveUseCase(get()) }
    factory { TogglePerspectiveLikeUseCase(get()) }
    factory { ReportPerspectiveUseCase(get()) }
    factory { LoadCommentsUseCase(get()) }
    factory { CreateCommentUseCase(get()) }
    factory { UpdateCommentUseCase(get()) }
    factory { DeleteCommentUseCase(get()) }
    factory { ToggleCommentLikeUseCase(get()) }
    factory { ReportCommentUseCase(get()) }
    factory { GetAlarmsUseCase(get()) }
    factory { GetAlarmDetailUseCase(get()) }
    factory { GetUnreadAlarmStatusUseCase(get()) }
    factory { ReadAlarmUseCase(get()) }
    factory { ReadAllAlarmsUseCase(get()) }
    factory { SearchBattlesUseCase(get()) }
    factory { GetMyPageInfoUseCase(get()) }
    factory { GetPointHistoryUseCase(get()) }
    factory { GetPhilosopherTypeUseCase(get()) }
    factory { GetDiscussionHistoryUseCase(get()) }
    factory { GetContentHistoryUseCase(get()) }
    factory { GetNotificationSettingsUseCase(get()) }
    factory { UpdateNotificationSettingsUseCase(get()) }
    factory { DeleteClassUseCase(get()) }
    factory { GetClassBattleUseCase(get()) }
    factory { GetClassBattleRecommendationsUseCase(get()) }
    factory { GetClassMembersUseCase(get()) }
    factory { RemoveMemberUseCase(get()) }
    factory { UpdateClassUseCase(get()) }
    factory { UpdateMyDisplayNameUseCase(get()) }
    factory { GetClassDetailUseCase(get()) }
    factory { GetMyClassTicketUseCase(get()) }
    factory { CreateClassUseCase(get()) }
    factory { CreateClassTopicDraftUseCase(get()) }
    factory { SuggestClassTopicsUseCase(get()) }
    factory { SelectClassTopicCandidateUseCase(get()) }
    factory { GetMyClassesUseCase(get()) }
    factory { JoinClassUseCase(get()) }
    factory { LeaveClassUseCase(get()) }
    factory { PreviewClassJoinUseCase(get()) }
    factory { PreviewClassTicketUseCase(get()) }
    factory { RegisterClassTicketUseCase(get()) }
    factory { SubmitClassPreVoteUseCase(get()) }
    factory { SubmitClassPostVoteUseCase(get()) }
    factory { CompleteClassTtsUseCase(get()) }
    factory { SubmitClassMidVoteUseCase(get()) }
    factory { GetClassDebateUseCase(get()) }
    factory { StartClassDebateUseCase(get()) }
    factory { SubmitClassDebateReplyUseCase(get()) }
    factory { RetryClassDebateUseCase(get()) }
    factory { GetClassResultUseCase(get()) }
    factory { GetClassResultMyReportUseCase(get()) }
    factory { GetClassResultInsightUseCase(get()) }
    factory { GetClassResultMyActivityUseCase(get()) }
    factory { RetryClassResultInsightUseCase(get()) }
    factory { RetryClassResultMyReportUseCase(get()) }
    factory { GetBattleDetailUseCase(get()) }
    factory { GetBattleStatusUseCase(get()) }
    factory { GetVoteStatsUseCase(get()) }
    factory { GetMyVoteHistoryUseCase(get()) }
    factory { SubmitVoteUseCase(get()) }
    factory { GetPhilosopherTypeShareKeyUseCase(get()) }
    factory { GetSharedPhilosopherTypeUseCase(get()) }
    factory { SubmitBattleProposalUseCase(get()) }
    factory { GetWeeklyAttendanceUseCase(get()) }
    factory { CheckAttendanceUseCase(get()) }
    factory { FetchTodayBattlesUseCase(get()) }
    factory { FetchBattleScenarioUseCase(get()) }
    factory { ScenarioUseCases(fetchBattleScenarioUseCase = get()) }
}

private val presentationModule = module {
    single { AlarmChangeBus() }
    single { ClassChangeBus() }
    single { PerspectiveChangeBus() }
    viewModel {
        AppViewModel(
            isPushSupported = devicePlatform != null,
            registerDeviceUseCase = get(),
            getFcmTokenUseCase = get(),
            saveFcmTokenUseCase = get(),
            checkRefreshToken = get(),
            checkNotificationPermissionAskedUseCase = get(),
            saveNotificationPermissionAskedUseCase = get()
        )
    }
    viewModel {
        LoginViewModel(
            loginUseCase = get(),
            refreshAccessTokenUseCase = get(),
            preferencesUseCases = get()
        )
    }
    viewModel {
        HomeViewModel(
            homeUseCases = get(),
            getWeeklyBestPerspectivesUseCase = get(),
            getUnreadAlarmStatusUseCase = get(),
            getWeeklyAttendanceUseCase = get(),
            checkAttendanceUseCase = get(),
            alarmChangeBus = get()
        )
    }
    viewModel {
        ExploreViewModel(
            searchBattlesUseCase = get(),
            getUnreadAlarmStatusUseCase = get(),
            alarmChangeBus = get()
        )
    }
    viewModel {
        MyViewModel(
            getMyPageInfoUseCase = get(),
            getUnreadAlarmStatusUseCase = get(),
            alarmChangeBus = get()
        )
    }
    viewModel { PointViewModel(getPointHistoryUseCase = get()) }
    viewModel { BattleProposalViewModel(submitBattleProposalUseCase = get()) }
    viewModel { (contentSharer: ContentSharer) ->
        PhilosopherTypeViewModel(
            contentSharer = contentSharer,
            getPhilosopherTypeUseCase = get(),
            getPhilosopherTypeShareKeyUseCase = get()
        )
    }
    viewModel { DiscussionHistoryViewModel(getDiscussionHistoryUseCase = get()) }
    viewModel { ContentHistoryViewModel(getContentHistoryUseCase = get()) }
    viewModel {
        AlarmViewModel(
            getAlarmsUseCase = get(),
            getUnreadAlarmStatusUseCase = get(),
            readAlarmUseCase = get(),
            readAllAlarmsUseCase = get(),
            alarmChangeBus = get()
        )
    }
    viewModel {
        NoticeEventViewModel(
            savedStateHandle = get(),
            getAlarmsUseCase = get()
        )
    }
    viewModel {
        NoticeEventDetailViewModel(
            savedStateHandle = get(),
            getAlarmDetailUseCase = get(),
            readAlarmUseCase = get()
        )
    }
    viewModel {
        SettingViewModel(
            logoutUseCase = get(),
            getFcmTokenUseCase = get()
        )
    }
    viewModel { (notificationPermissionChecker: NotificationPermissionChecker) ->
        SettingAlarmViewModel(
            notificationPermissionChecker = notificationPermissionChecker,
            getNotificationSettingsUseCase = get(),
            updateNotificationSettingsUseCase = get()
        )
    }
    viewModel {
        WithdrawViewModel(
            getMyPageInfoUseCase = get(),
            withdrawUseCase = get()
        )
    }
    viewModel { ClassViewModel(getMyClassTicketUseCase = get()) }
    viewModel {
        MyClassViewModel(
            getMyClassesUseCase = get(),
            deleteClassUseCase = get(),
            leaveClassUseCase = get(),
            classChangeBus = get()
        )
    }
    viewModel {
        ClassCreateViewModel(
            getMyClassTicketUseCase = get(),
            getClassBattleRecommendationsUseCase = get(),
            createClassTopicDraftUseCase = get(),
            suggestClassTopicsUseCase = get(),
            selectClassTopicCandidateUseCase = get(),
            createClassUseCase = get()
        )
    }
    viewModel { (audioPlayer: AudioPlayer) ->
        ClassBattlePreviewViewModel(
            audioPlayer = audioPlayer,
            savedStateHandle = get(),
            scenarioUseCases = get()
        )
    }
    viewModel {
        ClassDetailViewModel(
            savedStateHandle = get(),
            getClassDetailUseCase = get(),
            getClassBattleUseCase = get(),
            deleteClassUseCase = get(),
            leaveClassUseCase = get(),
            classChangeBus = get()
        )
    }
    viewModel {
        ClassEditViewModel(
            savedStateHandle = get(),
            getClassDetailUseCase = get(),
            getClassBattleUseCase = get(),
            updateClassUseCase = get(),
            classChangeBus = get()
        )
    }
    viewModel {
        ClassJoinViewModel(
            previewClassJoinUseCase = get(),
            joinClassUseCase = get()
        )
    }
    viewModel {
        ClassMemberViewModel(
            savedStateHandle = get(),
            getClassDetailUseCase = get(),
            getClassMembersUseCase = get(),
            updateMyDisplayNameUseCase = get(),
            removeMemberUseCase = get(),
            classChangeBus = get()
        )
    }
    viewModel { (contentSharer: ContentSharer) ->
        ClassShareViewModel(
            savedStateHandle = get(),
            contentSharer = contentSharer,
            getClassDetailUseCase = get(),
            getClassBattleUseCase = get()
        )
    }
    viewModel {
        ClassDebateViewModel(
            savedStateHandle = get(),
            getClassBattleUseCase = get(),
            getClassDebateUseCase = get(),
            startClassDebateUseCase = get(),
            submitClassDebateReplyUseCase = get(),
            retryClassDebateUseCase = get()
        )
    }
    viewModel {
        ClassResultViewModel(
            savedStateHandle = get(),
            getClassResultUseCase = get(),
            getClassResultMyReportUseCase = get(),
            getClassResultInsightUseCase = get(),
            getClassResultMyActivityUseCase = get(),
            getClassDetailUseCase = get(),
            getClassBattleUseCase = get(),
            retryClassResultInsightUseCase = get(),
            retryClassResultMyReportUseCase = get()
        )
    }
    viewModel {
        ClassMyOpinionViewModel(
            savedStateHandle = get(),
            getMyPerspectivesUseCase = get(),
            getClassMembersUseCase = get(),
            getClassResultMyActivityUseCase = get()
        )
    }
    viewModel { (classVoteType: ClassVoteType) ->
        ClassVoteViewModel(
            classVoteType = classVoteType,
            savedStateHandle = get(),
            getClassDetailUseCase = get(),
            getClassBattleUseCase = get(),
            submitClassPreVoteUseCase = get(),
            submitClassPostVoteUseCase = get()
        )
    }
    viewModel { TicketViewModel(getMyClassTicketUseCase = get()) }
    viewModel {
        TicketRegisterViewModel(
            previewClassTicketUseCase = get(),
            getMyClassTicketUseCase = get(),
            registerClassTicketUseCase = get()
        )
    }
    viewModel {
        TicketRegisterCompleteViewModel(getMyClassTicketUseCase = get())
    }
    viewModel {
        SharedPhilosopherTypeViewModel(
            savedStateHandle = get(),
            getSharedPhilosopherTypeUseCase = get()
        )
    }
    viewModel {
        BattleRoutingViewModel(
            savedStateHandle = get(),
            getBattleStatusUseCase = get()
        )
    }
    viewModel { (voteType: VoteType, contentSharer: ContentSharer) ->
        VoteViewModel(
            voteType = voteType,
            contentSharer = contentSharer,
            savedStateHandle = get(),
            getBattleDetailUseCase = get(),
            submitVoteUseCase = get()
        )
    }
    viewModel { (audioPlayer: AudioPlayer) ->
        ScenarioViewModel(
            audioPlayer = audioPlayer,
            savedStateHandle = get(),
            fetchBattleScenarioUseCase = get(),
            getClassBattleUseCase = get(),
            submitClassMidVoteUseCase = get(),
            completeClassTtsUseCase = get()
        )
    }
    viewModel {
        PerspectiveViewModel(
            savedStateHandle = get(),
            loadPerspectivesUseCase = get(),
            getMyPerspectivesUseCase = get(),
            createPerspectiveUseCase = get(),
            updatePerspectiveUseCase = get(),
            deletePerspectiveUseCase = get(),
            togglePerspectiveLikeUseCase = get(),
            reportPerspectiveUseCase = get(),
            getVoteStatsUseCase = get(),
            getMyVoteHistoryUseCase = get(),
            getClassDetailUseCase = get(),
            perspectiveChangeBus = get()
        )
    }
    viewModel {
        CommentViewModel(
            savedStateHandle = get(),
            loadMainPerspectiveUseCase = get(),
            togglePerspectiveLikeUseCase = get(),
            updatePerspectiveUseCase = get(),
            deletePerspectiveUseCase = get(),
            reportPerspectiveUseCase = get(),
            loadCommentsUseCase = get(),
            createCommentUseCase = get(),
            updateCommentUseCase = get(),
            deleteCommentUseCase = get(),
            toggleCommentLikeUseCase = get(),
            reportCommentUseCase = get(),
            getClassDetailUseCase = get(),
            perspectiveChangeBus = get()
        )
    }
    viewModel { (contentSharer: ContentSharer) ->
        TodayBattleViewModel(
            contentSharer = contentSharer,
            fetchTodayBattlesUseCase = get(),
            getBattleStatusUseCase = get(),
            submitVoteUseCase = get()
        )
    }
}

fun appModules(): List<Module> {
    val httpLogger: ((String) -> Unit)? =
        if (AppConfig.IS_DEBUG) { message -> logDebug(HTTP_LOG_TAG, message) } else null

    return listOf(
        dataModule(
            baseUrl = AppConfig.API_BASE_URL,
            httpLogger = httpLogger,
            devicePlatform = devicePlatform
        ),
        useCaseModule,
        presentationModule
    )
}