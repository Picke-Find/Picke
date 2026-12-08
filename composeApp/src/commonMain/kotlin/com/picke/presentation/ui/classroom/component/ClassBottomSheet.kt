package com.picke.presentation.ui.classroom.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.component.PickeBottomSheetDragHandle
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens

private object ClassBottomSheetDimens {
    val cornerRadius = 28.dp
    val handleBottomPadding = 10.dp
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassBottomSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = sheetState,
        shape = RoundedCornerShape(
            topStart = ClassBottomSheetDimens.cornerRadius,
            topEnd = ClassBottomSheetDimens.cornerRadius
        ),
        containerColor = PickeTheme.colors.colorBackgroundWhite,
        dragHandle = {
            PickeBottomSheetDragHandle(
                modifier = Modifier.padding(
                    top = SpacingTokens.s12,
                    bottom = ClassBottomSheetDimens.handleBottomPadding
                ),
                color = PickeTheme.colors.gray50
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = SpacingTokens.s20)
                .navigationBarsPadding(),
            content = content
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ClassBottomSheetPreview() {
    PickeTheme {
        ClassBottomSheet(onDismiss = {}) {
            Text(
                text = "바텀시트 내용",
                modifier = Modifier.padding(SpacingTokens.s16),
                style = PickeTheme.typography.headingMd
            )
        }
    }
}