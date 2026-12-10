package com.picke.presentation.ui.classroom.classvote.model

import com.picke.presentation.ui.vote.model.VoteType

enum class ClassVoteType(val voteType: VoteType) {
    PRE(VoteType.PRE),
    POST(VoteType.POST),
    RESULT(VoteType.PRE)
}