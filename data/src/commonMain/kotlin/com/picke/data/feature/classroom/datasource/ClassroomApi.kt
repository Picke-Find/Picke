package com.picke.data.feature.classroom.datasource

import com.picke.data.common.model.BaseResponse
import com.picke.data.feature.classroom.model.ClassBattleDetailResponseDto
import com.picke.data.feature.classroom.model.ClassBattleRecommendationResponseDto
import com.picke.data.feature.classroom.model.ClassCreateRequestDto
import com.picke.data.feature.classroom.model.ClassDebateReplyRequestDto
import com.picke.data.feature.classroom.model.ClassDebateResponseDto
import com.picke.data.feature.classroom.model.ClassDetailResponseDto
import com.picke.data.feature.classroom.model.ClassJoinPreviewResponseDto
import com.picke.data.feature.classroom.model.ClassJoinRequestDto
import com.picke.data.feature.classroom.model.ClassMemberNameUpdateRequestDto
import com.picke.data.feature.classroom.model.ClassMemberResponseDto
import com.picke.data.feature.classroom.model.ClassMidVoteRequestDto
import com.picke.data.feature.classroom.model.ClassResultInsightResponseDto
import com.picke.data.feature.classroom.model.ClassResultMyActivityResponseDto
import com.picke.data.feature.classroom.model.ClassResultMyReportResponseDto
import com.picke.data.feature.classroom.model.ClassResultResponseDto
import com.picke.data.feature.classroom.model.ClassTicketPreviewResponseDto
import com.picke.data.feature.classroom.model.ClassTicketRegisterRequestDto
import com.picke.data.feature.classroom.model.ClassTicketResponseDto
import com.picke.data.feature.classroom.model.ClassTopicDraftRequestDto
import com.picke.data.feature.classroom.model.ClassTopicDraftResponseDto
import com.picke.data.feature.classroom.model.ClassTopicSelectRequestDto
import com.picke.data.feature.classroom.model.ClassTopicVersionResponseDto
import com.picke.data.feature.classroom.model.ClassUpdateRequestDto
import com.picke.data.feature.classroom.model.MyClassResponseDto
import com.picke.data.feature.vote.model.VoteRequestDto
import com.picke.data.feature.vote.model.VoteResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.timeout
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

private const val TOPIC_SUGGEST_TIMEOUT_MILLIS = 60_000L

internal class ClassroomApi(
    private val httpClient: HttpClient
) {

    suspend fun getMyClassTicket(): BaseResponse<ClassTicketResponseDto> =
        httpClient.get("api/v1/class-tickets/me").body()

    suspend fun previewClassTicket(code: String): BaseResponse<ClassTicketPreviewResponseDto> =
        httpClient.get("api/v1/class-tickets/preview") {
            parameter("code", code)
        }.body()

    suspend fun registerClassTicket(request: ClassTicketRegisterRequestDto): BaseResponse<ClassTicketResponseDto> =
        httpClient.post("api/v1/class-tickets/register") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun getMyClasses(): BaseResponse<List<MyClassResponseDto>> =
        httpClient.get("api/v1/classes").body()

    suspend fun getClassDetail(classId: Long): BaseResponse<ClassDetailResponseDto> =
        httpClient.get("api/v1/classes/$classId").body()

    suspend fun createClass(request: ClassCreateRequestDto): BaseResponse<ClassDetailResponseDto> =
        httpClient.post("api/v1/classes") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun updateClass(
        classId: Long,
        request: ClassUpdateRequestDto
    ): BaseResponse<ClassDetailResponseDto> =
        httpClient.patch("api/v1/classes/$classId") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun deleteClass(classId: Long): BaseResponse<Unit> =
        httpClient.delete("api/v1/classes/$classId").body()

    suspend fun getClassBattle(classId: Long): BaseResponse<ClassBattleDetailResponseDto> =
        httpClient.get("api/v1/classes/$classId/battle").body()

    suspend fun getClassBattleRecommendations(
        difficulty: String,
        categories: List<String>,
        keyword: String?
    ): BaseResponse<ClassBattleRecommendationResponseDto> =
        httpClient.get("api/v1/class-battle-recommendations") {
            parameter("difficulty", difficulty)
            categories.forEach { category -> parameter("categories", category) }
            parameter("keyword", keyword)
        }.body()

    suspend fun createClassTopicDraft(
        request: ClassTopicDraftRequestDto
    ): BaseResponse<ClassTopicDraftResponseDto> =
        httpClient.post("api/v1/class-topic-drafts") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun suggestClassTopics(draftId: Long): BaseResponse<ClassTopicDraftResponseDto> =
        httpClient.post("api/v1/class-topic-drafts/$draftId/suggestions") {
            timeout {
                requestTimeoutMillis = TOPIC_SUGGEST_TIMEOUT_MILLIS
                socketTimeoutMillis = TOPIC_SUGGEST_TIMEOUT_MILLIS
            }
        }.body()

    suspend fun selectClassTopicCandidate(
        draftId: Long,
        request: ClassTopicSelectRequestDto
    ): BaseResponse<ClassTopicVersionResponseDto> =
        httpClient.post("api/v1/class-topic-drafts/$draftId/selection") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun previewClassJoin(inviteCode: String): BaseResponse<ClassJoinPreviewResponseDto> =
        httpClient.get("api/v1/classes/join/preview") {
            parameter("inviteCode", inviteCode)
        }.body()

    suspend fun joinClass(request: ClassJoinRequestDto): BaseResponse<ClassDetailResponseDto> =
        httpClient.post("api/v1/classes/join") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun getClassMembers(classId: Long): BaseResponse<List<ClassMemberResponseDto>> =
        httpClient.get("api/v1/classes/$classId/members").body()

    suspend fun updateMyDisplayName(
        classId: Long,
        request: ClassMemberNameUpdateRequestDto
    ): BaseResponse<ClassMemberResponseDto> =
        httpClient.patch("api/v1/classes/$classId/members/me") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun leaveClass(classId: Long): BaseResponse<Unit> =
        httpClient.delete("api/v1/classes/$classId/members/me").body()

    suspend fun removeMember(classId: Long, memberId: Long): BaseResponse<Unit> =
        httpClient.delete("api/v1/classes/$classId/members/$memberId").body()

    suspend fun submitClassPreVote(
        classId: Long,
        request: VoteRequestDto
    ): BaseResponse<VoteResponseDto> =
        httpClient.post("api/v1/classes/$classId/battle/votes/pre") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun submitClassPostVote(
        classId: Long,
        request: VoteRequestDto
    ): BaseResponse<VoteResponseDto> =
        httpClient.post("api/v1/classes/$classId/battle/votes/post") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun completeClassTts(classId: Long): BaseResponse<Unit> =
        httpClient.post("api/v1/classes/$classId/battle/votes/tts-complete").body()

    suspend fun submitClassMidVote(
        classId: Long,
        request: ClassMidVoteRequestDto
    ): BaseResponse<VoteResponseDto> =
        httpClient.post("api/v1/classes/$classId/battle/votes/mid") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun getClassDebate(classId: Long): BaseResponse<ClassDebateResponseDto> =
        httpClient.get("api/v1/classes/$classId/battle/debate").body()

    suspend fun startClassDebate(classId: Long): BaseResponse<ClassDebateResponseDto> =
        httpClient.post("api/v1/classes/$classId/battle/debate").body()

    suspend fun submitClassDebateReply(
        classId: Long,
        request: ClassDebateReplyRequestDto
    ): BaseResponse<ClassDebateResponseDto> =
        httpClient.post("api/v1/classes/$classId/battle/debate/replies") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun retryClassDebate(classId: Long): BaseResponse<ClassDebateResponseDto> =
        httpClient.post("api/v1/classes/$classId/battle/debate/retry").body()

    suspend fun getClassResult(classId: Long): BaseResponse<ClassResultResponseDto> =
        httpClient.get("api/v1/classes/$classId/result").body()

    suspend fun getClassResultMyReport(classId: Long): BaseResponse<ClassResultMyReportResponseDto> =
        httpClient.get("api/v1/classes/$classId/result/my-report").body()

    suspend fun getClassResultInsight(classId: Long): BaseResponse<ClassResultInsightResponseDto> =
        httpClient.get("api/v1/classes/$classId/result/insight").body()

    suspend fun getClassResultMyActivity(
        classId: Long,
        cursor: String?
    ): BaseResponse<ClassResultMyActivityResponseDto> =
        httpClient.get("api/v1/classes/$classId/result/my-activity") {
            parameter("cursor", cursor)
        }.body()

    suspend fun retryClassResultInsight(classId: Long): BaseResponse<ClassResultInsightResponseDto> =
        httpClient.post("api/v1/classes/$classId/result/insight/retry").body()

    suspend fun retryClassResultMyReport(classId: Long): BaseResponse<ClassResultMyReportResponseDto> =
        httpClient.post("api/v1/classes/$classId/result/my-report/retry").body()
}