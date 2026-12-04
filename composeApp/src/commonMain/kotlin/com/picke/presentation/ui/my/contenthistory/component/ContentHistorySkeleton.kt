package com.picke.presentation.ui.my.contenthistory.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.component.PickeCommentCardSkeleton
import com.picke.presentation.ui.component.PickeCommentCardStyle
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private const val SKELETON_ITEM_COUNT = 4

@Composable
fun ContentHistorySkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
    ) {
        repeat(SKELETON_ITEM_COUNT) {
            PickeCommentCardSkeleton(style = PickeCommentCardStyle.OUTLINED)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ContentHistorySkeletonPreview() {
    PickeTheme {
        ContentHistorySkeleton()
    }
}