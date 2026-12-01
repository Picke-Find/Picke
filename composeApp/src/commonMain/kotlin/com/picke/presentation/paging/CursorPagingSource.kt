package com.picke.presentation.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState

data class CursorPage<T>(
    val items: List<T>,
    val nextCursor: String?
)

internal class CursorPagingSource<T : Any>(
    private val loadPage: suspend (cursor: String?) -> Result<CursorPage<T>>
) : PagingSource<String, T>() {

    override fun getRefreshKey(state: PagingState<String, T>): String? = null

    override suspend fun load(params: LoadParams<String>): LoadResult<String, T> =
        loadPage(params.key).fold(
            onSuccess = { page ->
                LoadResult.Page(
                    data = page.items,
                    prevKey = null,
                    nextKey = page.nextCursor
                )
            },
            onFailure = { exception -> LoadResult.Error(exception) }
        )
}