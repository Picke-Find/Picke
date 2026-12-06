package com.picke.presentation.ui.my.battleproposal.component

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.resources.Res
import com.picke.resources.battle_proposal_required
import org.jetbrains.compose.resources.stringResource

@Composable
fun BattleProposalFieldLabel(
    text: String,
    isRequired: Boolean,
    modifier: Modifier = Modifier
) {
    val requiredColor = PickeTheme.colors.colorTextPrimary
    val requiredMark = stringResource(Res.string.battle_proposal_required)

    Text(
        text = buildAnnotatedString {
            append(text)
            if (isRequired) {
                withStyle(SpanStyle(color = requiredColor)) { append(requiredMark) }
            }
        },
        modifier = modifier,
        color = PickeTheme.colors.colorTextBasic,
        style = PickeTheme.typography.bodySmSemiBold
    )
}

@Preview(showBackground = true)
@Composable
private fun BattleProposalFieldLabelPreview() {
    PickeTheme {
        Column {
            BattleProposalFieldLabel(
                text = "주제",
                isRequired = true
            )

            BattleProposalFieldLabel(
                text = "부가 설명 (선택)",
                isRequired = false
            )
        }
    }
}