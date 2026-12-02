package com.picke.presentation.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.picke.domain.common.model.CursorPageBoard

data class CursorPage<T>(
    val items: List<T>,
    val nextCursor: String?
)

fun <T, R> CursorPageBoard<T>.toCursorPage(transform: (T) -> R): CursorPage<R> = CursorPage(
    items = items.map(transform),
    nextCursor = nextCursor.takeIf { hasNext && items.isNotEmpty() }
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