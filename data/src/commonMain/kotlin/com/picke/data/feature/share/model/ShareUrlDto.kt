package com.picke.data.feature.share.model

import com.picke.domain.feature.share.model.ShareUrl
import kotlinx.serialization.Serializable

@Serializable
data class ShareUrlDto(
    val shareUrl: String
)

fun ShareUrlDto.toDomainModel(): ShareUrl = ShareUrl(
    shareUrl = shareUrl
)