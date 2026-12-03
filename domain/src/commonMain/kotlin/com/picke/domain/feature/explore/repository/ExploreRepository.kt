package com.picke.domain.feature.explore.repository

import com.picke.domain.feature.explore.model.ExplorePageBoard

interface ExploreRepository {
    suspend fun searchBattles(
        category: String?,
        sort: String,
        cursor: String?,
        size: Int
    ): Result<ExplorePageBoard>
}