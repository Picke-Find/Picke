package com.picke.data.di

import com.picke.data.common.local.LocalPreferencesRepositoryImpl
import com.picke.data.common.local.PreferencesManager
import com.picke.data.common.network.TokenRefresher
import com.picke.data.common.network.createPickeHttpClient
import com.picke.data.feature.alarm.datasource.AlarmApi
import com.picke.data.feature.alarm.repository.AlarmRepositoryImpl
import com.picke.data.feature.attendance.datasource.AttendanceApi
import com.picke.data.feature.attendance.repository.AttendanceRepositoryImpl
import com.picke.data.feature.auth.datasource.AuthApi
import com.picke.data.feature.auth.repository.AuthRepositoryImpl
import com.picke.data.feature.battle.datasource.BattleApi
import com.picke.data.feature.battle.repository.BattleRepositoryImpl
import com.picke.data.feature.battleproposal.datasource.BattleProposalApi
import com.picke.data.feature.battleproposal.repository.BattleProposalRepositoryImpl
import com.picke.data.feature.classroom.datasource.ClassroomApi
import com.picke.data.feature.classroom.repository.ClassroomRepositoryImpl
import com.picke.data.feature.comment.datasource.CommentApi
import com.picke.data.feature.comment.repository.CommentRepositoryImpl
import com.picke.data.feature.device.datasource.DeviceApi
import com.picke.data.feature.device.repository.DeviceRepositoryImpl
import com.picke.data.feature.explore.datasource.ExploreApi
import com.picke.data.feature.explore.repository.ExploreRepositoryImpl
import com.picke.data.feature.home.datasource.HomeApi
import com.picke.data.feature.home.repository.HomeRepositoryImpl
import com.picke.data.feature.mypage.datasource.MyPageApi
import com.picke.data.feature.mypage.repository.MyPageRepositoryImpl
import com.picke.data.feature.perspective.datasource.PerspectiveApi
import com.picke.data.feature.perspective.repository.PerspectiveRepositoryImpl
import com.picke.data.feature.scenario.datasource.ScenarioApi
import com.picke.data.feature.scenario.repository.ScenarioRepositoryImpl
import com.picke.data.feature.share.datasource.ShareApi
import com.picke.data.feature.share.repository.ShareRepositoryImpl
import com.picke.data.feature.todaybattle.datasource.TodayBattleApi
import com.picke.data.feature.todaybattle.repository.TodayBattleRepositoryImpl
import com.picke.data.feature.vote.datasource.VoteApi
import com.picke.data.feature.vote.repository.VoteRepositoryImpl
import com.picke.domain.common.local.LocalPreferencesRepository
import com.picke.domain.feature.alarm.repository.AlarmRepository
import com.picke.domain.feature.attendance.repository.AttendanceRepository
import com.picke.domain.feature.auth.repository.AuthRepository
import com.picke.domain.feature.battle.repository.BattleRepository
import com.picke.domain.feature.battleproposal.repository.BattleProposalRepository
import com.picke.domain.feature.classroom.repository.ClassroomRepository
import com.picke.domain.feature.comment.repository.CommentRepository
import com.picke.domain.feature.device.repository.DeviceRepository
import com.picke.domain.feature.explore.repository.ExploreRepository
import com.picke.domain.feature.home.repository.HomeRepository
import com.picke.domain.feature.mypage.repository.MyPageRepository
import com.picke.domain.feature.perspective.repository.PerspectiveRepository
import com.picke.domain.feature.scenario.repository.ScenarioRepository
import com.picke.domain.feature.share.repository.ShareRepository
import com.picke.domain.feature.todaybattle.repository.TodayBattleRepository
import com.picke.domain.feature.vote.repository.VoteRepository
import com.russhwolf.settings.Settings
import org.koin.core.module.Module
import org.koin.dsl.module

fun dataModule(
    baseUrl: String,
    httpLogger: ((String) -> Unit)?,
    devicePlatform: String?
): Module = module {
    single<Settings> { Settings() }
    single { PreferencesManager(get()) }
    single { TokenRefresher(baseUrl, get()) }
    single {
        createPickeHttpClient(
            baseUrl = baseUrl,
            preferencesManager = get(),
            tokenRefresher = get(),
            httpLogger = httpLogger
        )
    }

    single { AuthApi(get()) }
    single { HomeApi(get()) }
    single { PerspectiveApi(get()) }
    single { CommentApi(get()) }
    single { AlarmApi(get()) }
    single { BattleApi(get()) }
    single { VoteApi(get()) }
    single { ShareApi(get()) }
    single { ScenarioApi(get()) }
    single { ExploreApi(get()) }
    single { MyPageApi(get()) }
    single { ClassroomApi(get()) }
    single { BattleProposalApi(get()) }
    single { AttendanceApi(get()) }
    single { TodayBattleApi(get()) }
    single { DeviceApi(get()) }

    single<LocalPreferencesRepository> { LocalPreferencesRepositoryImpl(get()) }
    single<AuthRepository> {
        AuthRepositoryImpl(
            authApi = get(),
            preferencesManager = get(),
            tokenRefresher = get(),
            httpClient = get()
        )
    }
    single<DeviceRepository> {
        DeviceRepositoryImpl(deviceApi = get(), devicePlatform = devicePlatform)
    }
    single<HomeRepository> { HomeRepositoryImpl(get()) }
    single<PerspectiveRepository> { PerspectiveRepositoryImpl(get()) }
    single<CommentRepository> { CommentRepositoryImpl(get()) }
    single<AlarmRepository> { AlarmRepositoryImpl(get()) }
    single<BattleRepository> { BattleRepositoryImpl(get()) }
    single<VoteRepository> { VoteRepositoryImpl(get()) }
    single<ShareRepository> { ShareRepositoryImpl(get()) }
    single<ScenarioRepository> { ScenarioRepositoryImpl(get()) }
    single<ExploreRepository> { ExploreRepositoryImpl(get()) }
    single<MyPageRepository> { MyPageRepositoryImpl(get()) }
    single<ClassroomRepository> { ClassroomRepositoryImpl(get()) }
    single<BattleProposalRepository> { BattleProposalRepositoryImpl(get()) }
    single<AttendanceRepository> { AttendanceRepositoryImpl(get()) }
    single<TodayBattleRepository> { TodayBattleRepositoryImpl(get()) }
}