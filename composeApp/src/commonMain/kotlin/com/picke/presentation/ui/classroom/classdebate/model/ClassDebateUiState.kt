package com.picke.presentation.ui.classroom.classdebate.model

data class ClassDebateUiState(
    val isLoading: Boolean = true,
    val isRequesting: Boolean = false,
    val battleTitle: String = "",
    val debate: ClassDebateUiModel? = null,
    val failedReply: ClassDebateFailedReply? = null,
    val replyRejectionMessage: String? = null,
    val isFinalVoteDialogVisible: Boolean = false
) {
    val isFinished: Boolean
        get() = debate?.status == ClassDebateStatus.COMPLETED

    val displayRound: Int
        get() = debate?.round?.coerceIn(1, TOTAL_ROUNDS) ?: 1

    val isOpponentGenerating: Boolean
        get() = isRequesting || debate?.status == ClassDebateStatus.GENERATING

    val isOpponentFailed: Boolean
        get() = !isRequesting && debate?.status == ClassDebateStatus.FAILED

    val isRetryVisible: Boolean
        get() = isOpponentFailed && debate?.canRetry == true

    val isReplyEnabled: Boolean
        get() = debate?.canReply == true && !isRequesting

    internal fun isReplySendable(content: String): Boolean {
        val replyMinLength = debate?.replyMinLength ?: return false
        return isReplyEnabled && content.length >= replyMinLength
    }

    companion object {
        const val TOTAL_ROUNDS = 3
    }
}