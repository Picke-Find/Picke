package com.picke.presentation.ui.classroom.classmember.model

internal sealed interface ClassMemberMutation {

    data class MembersLoaded(
        val capacity: Int,
        val members: List<ClassMemberUiModel>
    ) : ClassMemberMutation

    data object MembersLoadFailed : ClassMemberMutation
}