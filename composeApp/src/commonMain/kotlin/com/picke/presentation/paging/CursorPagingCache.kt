package com.picke.presentation.paging

import androidx.paging.InvalidatingPagingSourceFactory
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import androidx.paging.map
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.job
import kotlinx.coroutines.plus

private const val PAGE_SIZE = 20
private const val PREFETCH_DISTANCE = 3

class CursorPagingCache<K, T : Any>(
    private val scope: CoroutineScope,
    private val loadPage: suspend (key: K, cursor: String?, size: Int) -> Result<CursorPage<T>>
) {
    private val entries = mutableMapOf<K, Entry<T>>()

    fun get(key: K): Flow<PagingData<T>> = entries.getOrPut(key) { createEntry(key) }.flow

    fun refresh(key: K) {
        entries[key]?.sourceFactory?.invalidate()
    }

    fun retainOnly(key: K) {
        val otherKeys = entries.keys.filter { it != key }
        otherKeys.forEach { otherKey ->
            entries.remove(otherKey)?.job?.cancel()
        }
    }

    fun removeItems(isRemoved: (T) -> Boolean) {
        editItems { item -> item.takeUnless(isRemoved) }
    }

    fun updateItems(update: (T) -> T): (T) -> T {
        editItems(update)
        return update
    }

    fun cancelUpdate(update: (T) -> T) {
        entries.values.forEach { entry ->
            entry.edits.update { edits -> edits.filterNot { it === update } }
        }
    }

    private fun editItems(edit: (T) -> T?) {
        entries.values.forEach { entry ->
            entry.edits.update { it + edit }
        }
    }

    private fun createEntry(key: K): Entry<T> {
        val job = Job(scope.coroutineContext.job)
        val entryScope = scope + job
        val config = PagingConfig(
            pageSize = PAGE_SIZE,
            prefetchDistance = PREFETCH_DISTANCE,
            enablePlaceholders = false
        )
        val edits = MutableStateFlow<List<(T) -> T?>>(emptyList())
        val sourceFactory = InvalidatingPagingSourceFactory {
            CursorPagingSource { cursor ->
                val loadedEditCount = edits.value.size
                loadPage(key, cursor, PAGE_SIZE).onSuccess {
                    if (cursor == null) edits.update { it.drop(loadedEditCount) }
                }
            }
        }
        val pager = Pager(config = config, pagingSourceFactory = sourceFactory::invoke)
        val flow = pager.flow
            .cachedIn(entryScope)
            .combine(edits) { pagingData, itemEdits -> pagingData.applyEdits(itemEdits) }
            .cachedIn(entryScope)
        return Entry(flow = flow, sourceFactory = sourceFactory, edits = edits, job = job)
    }

    private fun PagingData<T>.applyEdits(edits: List<(T) -> T?>): PagingData<T> =
        filter { item -> edits.applyTo(item) != null }
            .map { item -> edits.applyTo(item) ?: item }

    private fun List<(T) -> T?>.applyTo(item: T): T? {
        var edited = item
        for (edit in this) {
            edited = edit(edited) ?: return null
        }
        return edited
    }

    private class Entry<T : Any>(
        val flow: Flow<PagingData<T>>,
        val sourceFactory: InvalidatingPagingSourceFactory<String, T>,
        val edits: MutableStateFlow<List<(T) -> T?>>,
        val job: Job
    )
}