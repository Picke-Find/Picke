package com.picke.presentation.paging

import androidx.paging.InvalidatingPagingSourceFactory
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.job
import kotlinx.coroutines.plus

private const val PAGE_SIZE = 10
private const val PREFETCH_DISTANCE = 1

class CursorPagingCache<K, T : Any>(
    private val scope: CoroutineScope,
    private val loadPage: suspend (key: K, cursor: String?, size: Int) -> Result<CursorPage<T>>
) {
    private val entries = mutableMapOf<K, Entry<T>>()
    private val removedItemChecks = MutableStateFlow<List<(T) -> Boolean>>(emptyList())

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
        removedItemChecks.update { it + isRemoved }
    }

    private fun createEntry(key: K): Entry<T> {
        val job = Job(scope.coroutineContext.job)
        val entryScope = scope + job
        val config = PagingConfig(
            pageSize = PAGE_SIZE,
            prefetchDistance = PREFETCH_DISTANCE,
            enablePlaceholders = false
        )
        val sourceFactory = InvalidatingPagingSourceFactory {
            CursorPagingSource { cursor -> loadPage(key, cursor, PAGE_SIZE) }
        }
        val pager = Pager(config = config, pagingSourceFactory = sourceFactory::invoke)
        val flow = pager.flow
            .cachedIn(entryScope)
            .combine(removedItemChecks) { pagingData, checks ->
                pagingData.filter { item -> checks.none { isRemoved -> isRemoved(item) } }
            }
            .cachedIn(entryScope)
        return Entry(flow = flow, sourceFactory = sourceFactory, job = job)
    }

    private class Entry<T : Any>(
        val flow: Flow<PagingData<T>>,
        val sourceFactory: InvalidatingPagingSourceFactory<String, T>,
        val job: Job
    )
}