package com.picke.presentation.ui.perspective

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.component.PickeCommentInput
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.comment_input_hint_perspective
import org.jetbrains.compose.resources.stringResource

@Composable
fun PerspectiveScreen(modifier: Modifier = Modifier) {
    val focusManager = LocalFocusManager.current

    val inputFieldState = rememberTextFieldState()
    val comments = remember { DummyData.dummyPerspectiveContents.toMutableStateList() }

    PerspectiveContent(
        comments = comments,
        inputFieldState = inputFieldState,
        onSubmitPerspective = {
            val content = inputFieldState.text.toString()
            if (content.isNotBlank()) {
                comments.add(content)
                inputFieldState.clearText()
                focusManager.clearFocus()
            }
        },
        modifier = modifier
    )
}

@Composable
private fun PerspectiveContent(
    comments: List<String>,
    inputFieldState: TextFieldState,
    onSubmitPerspective: () -> Unit,
    modifier: Modifier = Modifier
) {
    val inputHint = stringResource(Res.string.comment_input_hint_perspective)

    Scaffold(
        modifier = modifier,
        bottomBar = {
            PickeCommentInput(
                textFieldState = inputFieldState,
                hintText = inputHint,
                onSubmit = onSubmitPerspective
            )
        },
        containerColor = PickeTheme.colors.surfaceBeigeDefault
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(SpacingTokens.s16),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
        ) {
            items(comments) { comment ->
                Text(
                    text = comment,
                    color = PickeTheme.colors.textDefault,
                    style = PickeTheme.typography.bodySmMedium
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PerspectiveContentPreview() {
    PickeTheme {
        PerspectiveContent(
            comments = DummyData.dummyPerspectiveContents,
            inputFieldState = rememberTextFieldState(),
            onSubmitPerspective = {}
        )
    }
}