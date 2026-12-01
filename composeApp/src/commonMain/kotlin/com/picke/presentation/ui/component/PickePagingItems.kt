package com.picke.presentation.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import kotlinx.coroutines.flow.flowOf

fun <T : Any> LazyListScope.pagingItems(
    items: LazyPagingItems<T>,
    skeleton: @Composable () -> Unit,
    empty: @Composable LazyItemScope.() -> Unit,
    itemContent: @Composable LazyItemScope.(T) -> Unit
) {
    val isEmpty = items.itemCount == 0
    val refreshState = items.loadState.refresh
    val appendState = items.loadState.append

    items(count = items.itemCount) { index ->
        val item = items[index]
        if (item != null) {
            itemContent(item)
        }
    }

    when {
        isEmpty && refreshState is LoadState.Loading -> item { skeleton() }

        isEmpty && refreshState is LoadState.Error -> item { PagingLoadFailed(onClick = items::retry) }

        appendState is LoadState.Loading -> item { PagingLoading() }

        appendState is LoadState.Error -> item { PagingLoadFailed(onClick = items::retry) }

        isEmpty && appendState.endOfPaginationReached -> item { empty() }
    }
}

@Composable
private fun PagingLoading(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(SpacingTokens.s16),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = PickeTheme.colors.primary900)
    }
}

@Composable
private fun PagingLoadFailed(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PickeLoadFailedSection(
        modifier = modifier
            .fillMaxWidth()
            .padding(SpacingTokens.s16)
            .clickable(onClick = onClick)
    )
}

@Preview(showBackground = true)
@Composable
private fun PagingItemsPreview() {
    PickeTheme {
        val items = flowOf(PagingData.from(listOf("첫 번째", "두 번째")))
            .collectAsLazyPagingItems()

        LazyColumn {
            pagingItems(
                items = items,
                skeleton = {},
                empty = {}
            ) { item ->
                Text(text = item, modifier = Modifier.padding(SpacingTokens.s16))
            }
        }
    }
}