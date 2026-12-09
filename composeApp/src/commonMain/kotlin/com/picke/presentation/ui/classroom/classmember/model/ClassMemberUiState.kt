package com.picke.presentation.ui.classroom.classmember.model

data class ClassMemberUiState(
    val isLoading: Boolean = true,
    val query: String = "",
    val capacity: Int = 0,
    val members: List<ClassMemberUiModel>? = null,
    val isNameSheetVisible: Boolean = false,
    val editingName: String = "",
    val removingMember: ClassMemberUiModel? = null,
    val isRequesting: Boolean = false
) {
    val isOperatorViewer: Boolean
        get() = members?.any { it.isMe && it.isOperator } ?: false

    val myName: String
        get() = members?.firstOrNull { it.isMe }?.name ?: ""

    val isNameConfirmEnabled: Boolean
        get() = !isRequesting && editingName.isNotBlank()

    val participantCount: Int
        get() = members?.count { it.isParticipating } ?: 0

    val filteredMembers: List<ClassMemberUiModel>?
        get() = members
            ?.sortedWith(compareByDescending<ClassMemberUiModel> { it.isMe }.thenByDescending { it.isOperator })
            ?.filter { query.isBlank() || it.name.contains(query.trim()) }
}