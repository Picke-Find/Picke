package com.picke.presentation.ui.classroom.classdebate.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.classroom.classdebate.model.ClassDebateUiState
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.presentation.util.appendHighlighted
import com.picke.presentation.util.hasFinalConsonant
import com.picke.resources.Res
import com.picke.resources.class_debate_intro_choice
import com.picke.resources.class_debate_intro_choice_format_eul
import com.picke.resources.class_debate_intro_choice_format_reul
import com.picke.resources.class_debate_intro_opponent
import com.picke.resources.class_debate_intro_start_format_gwa
import com.picke.resources.class_debate_intro_start_format_wa
import org.jetbrains.compose.resources.stringResource

@Composable
fun ClassDebateIntro(
    myChoice: String,
    opponentName: String,
    totalRounds: Int,
    modifier: Modifier = Modifier
) {
    val choiceText = stringResource(Res.string.class_debate_intro_choice, myChoice)
    val opponentText = stringResource(Res.string.class_debate_intro_opponent, opponentName)
    val choiceLineRes = if (myChoice.hasFinalConsonant()) {
        Res.string.class_debate_intro_choice_format_eul
    } else {
        Res.string.class_debate_intro_choice_format_reul
    }
    val choiceLine = stringResource(choiceLineRes, choiceText)
    val startLineRes = if (opponentName.hasFinalConsonant()) {
        Res.string.class_debate_intro_start_format_gwa
    } else {
        Res.string.class_debate_intro_start_format_wa
    }
    val startLine = stringResource(startLineRes, opponentText, totalRounds)

    val highlightStyle = PickeTheme.typography.captionMdBold
        .copy(color = PickeTheme.colors.textDefault)
        .toSpanStyle()

    val introText = remember(choiceLine, startLine, highlightStyle) {
        buildAnnotatedString {
            appendHighlighted(text = choiceLine, highlight = choiceText, style = highlightStyle)
            append("\n")
            appendHighlighted(text = startLine, highlight = opponentText, style = highlightStyle)
        }
    }

    Text(
        text = introText,
        modifier = modifier
            .fillMaxWidth()
            .background(PickeTheme.colors.beige500, RoundedCornerShape(RadiusTokens.default))
            .padding(vertical = SpacingTokens.s12),
        color = PickeTheme.colors.textDefault,
        textAlign = TextAlign.Center,
        style = PickeTheme.typography.captionMdMedium
    )
}

@Preview(showBackground = true)
@Composable
private fun ClassDebateIntroPreview() {
    PickeTheme {
        ClassDebateIntro(
            myChoice = DummyData.dummyClassDebate.myChoice,
            opponentName = DummyData.dummyClassDebate.opponentName,
            totalRounds = ClassDebateUiState.TOTAL_ROUNDS
        )
    }
}