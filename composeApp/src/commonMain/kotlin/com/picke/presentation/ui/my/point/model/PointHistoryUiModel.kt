package com.picke.presentation.ui.my.point.model

import com.picke.domain.feature.mypage.model.CreditHistoryItem
import com.picke.presentation.util.formatDate
import kotlin.math.absoluteValue

data class PointHistoryUiModel(
    val id: Long,
    val creditType: PointCreditType,
    val amount: Int,
    val isEarned: Boolean,
    val dateText: String
)

fun CreditHistoryItem.toUiModel(): PointHistoryUiModel =
    PointHistoryUiModel(
        id = id,
        creditType = PointCreditType.from(creditType),
        amount = amount.absoluteValue,
        isEarned = amount > 0,
        dateText = formatDate(createdAt)
    )