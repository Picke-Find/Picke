package com.picke.presentation.ui.classroom.classvote.model

internal sealed interface ClassVoteMutation {

    sealed interface RequestFinished : ClassVoteMutation

    data object RequestFailed : RequestFinished

    data class ClassVoteLoaded(val classVote: ClassVoteUiModel) : ClassVoteMutation

    data object ClassVoteLoadFailed : ClassVoteMutation
}