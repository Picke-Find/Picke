package com.picke.presentation.ui.comment.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.component.PickeCommentCardSkeleton
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private const val SKELETON_CARD_COUNT = 4

@Composable
fun CommentSkeleton(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        PickeCommentCardSkeleton()
        Spacer(modifier = Modifier.height(SpacingTokens.s20))
        CommentListSkeleton()
    }
}

@Composable
fun CommentListSkeleton(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        repeat(SKELETON_CARD_COUNT) {
            PickeCommentCardSkeleton()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CommentSkeletonPreview() {
    PickeTheme {
        CommentSkeleton()
    }
}