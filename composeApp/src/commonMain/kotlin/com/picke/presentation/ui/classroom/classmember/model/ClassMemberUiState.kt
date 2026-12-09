package com.picke.presentation.ui.classroom.classmember.model

data class ClassMemberUiState(
    val isLoading: Boolean = true,
    val query: String = "",
    val capacity: Int = 0,
    val members: List<ClassMemberUiModel>? = null
) {
    val participantCount: Int
        get() = members?.count { it.isParticipating } ?: 0

    val filteredMembers: List<ClassMemberUiModel>?
        get() = members
            ?.sortedWith(compareByDescending<ClassMemberUiModel> { it.isMe }.thenByDescending { it.isOperator })
            ?.filter { query.isBlank() || it.name.contains(query.trim()) }
}