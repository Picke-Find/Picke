package com.picke.presentation.ui.my.ticket.ticketregister.step

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.my.ticket.component.TicketHeadline
import com.picke.presentation.ui.my.ticket.ticketregister.component.TicketCodeField
import com.picke.presentation.ui.my.ticket.ticketregister.component.TicketCodeGuideItem
import com.picke.presentation.ui.my.ticket.ticketregister.model.TicketCodeGuide
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.ticket_register_code_check
import com.picke.resources.ticket_register_code_description
import com.picke.resources.ticket_register_code_headline
import com.picke.resources.ticket_register_guide_code_location
import com.picke.resources.ticket_register_guide_code_location_answer
import com.picke.resources.ticket_register_guide_join_code
import com.picke.resources.ticket_register_guide_join_code_answer
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TicketRegisterCodeStep(
    code: String,
    isCodeCheckEnabled: Boolean,
    onCodeChange: (String) -> Unit,
    onCodeCheckClick: () -> Unit,
    modifier: Modifier = Modifier,
    initiallyExpandedGuides: Boolean = false
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s40)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s32)) {
            TicketHeadline(
                title = stringResource(Res.string.ticket_register_code_headline),
                description = stringResource(Res.string.ticket_register_code_description)
            )

            TicketCodeField(
                code = code,
                onCodeChange = onCodeChange
            )

            Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s16)) {
                TicketCodeGuide.entries.forEach { guide ->
                    val questionRes = when (guide) {
                        TicketCodeGuide.CODE_LOCATION -> Res.string.ticket_register_guide_code_location
                        TicketCodeGuide.JOIN_CODE -> Res.string.ticket_register_guide_join_code
                    }
                    val answerRes = when (guide) {
                        TicketCodeGuide.CODE_LOCATION -> Res.string.ticket_register_guide_code_location_answer
                        TicketCodeGuide.JOIN_CODE -> Res.string.ticket_register_guide_join_code_answer
                    }

                    TicketCodeGuideItem(
                        question = stringResource(questionRes),
                        answer = stringResource(answerRes),
                        initiallyExpanded = initiallyExpandedGuides
                    )
                }
            }
        }

        PickeButton(
            text = stringResource(Res.string.ticket_register_code_check),
            onClick = onCodeCheckClick,
            enabled = isCodeCheckEnabled,
            disabledBackgroundColor = PickeTheme.colors.colorButtonSecondaryFillDisabled,
            disabledTextColor = PickeTheme.colors.colorTextDisabled
        )
    }
}

@Preview(name = "입력 전", showBackground = true)
@Composable
private fun TicketRegisterCodeStepPreview() {
    PickeTheme {
        TicketRegisterCodeStep(
            code = "",
            isCodeCheckEnabled = false,
            onCodeChange = {},
            onCodeCheckClick = {}
        )
    }
}

@Preview(name = "입력 후, 안내 펼침", showBackground = true)
@Composable
private fun TicketRegisterCodeStepFilledPreview() {
    PickeTheme {
        TicketRegisterCodeStep(
            code = "PICKE-30-DEMO",
            isCodeCheckEnabled = true,
            onCodeChange = {},
            onCodeCheckClick = {},
            initiallyExpandedGuides = true
        )
    }
}