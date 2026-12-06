package com.picke.presentation.ui.my.philosophertype.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.component.PickeBadge
import com.picke.presentation.ui.component.PickeBadgeColor
import com.picke.presentation.ui.component.ProfileImage
import com.picke.presentation.ui.component.ProfileImageKind
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherCardUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.my_menu_philosopher
import com.picke.resources.philosopher_type_name
import org.jetbrains.compose.resources.stringResource

@Composable
fun PhilosopherTypeProfile(
    label: String,
    philosopher: PhilosopherCardUiModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s24),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PhilosopherTypeHeadline(
            label = label,
            name = stringResource(Res.string.philosopher_type_name, philosopher.philosopherLabel),
            nameColor = PickeTheme.colors.textSubtler
        )

        ProfileImage(
            imageUrl = philosopher.imageUrl,
            size = ComponentNumberTokens.avatarLg,
            kind = ProfileImageKind.PHILOSOPHER
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s32),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = philosopher.description,
                color = PickeTheme.colors.textBody,
                textAlign = TextAlign.Center,
                style = PickeTheme.typography.bodySmRegular
            )

            if (philosopher.keywordTags.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)) {
                    philosopher.keywordTags.forEach { tag ->
                        PickeBadge(text = tag, color = PickeBadgeColor.OUTLINED)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PhilosopherTypeProfilePreview() {
    PickeTheme {
        PhilosopherTypeProfile(
            label = stringResource(Res.string.my_menu_philosopher),
            philosopher = DummyData.dummyPhilosopherType.myPhilosopher,
            modifier = Modifier.padding(SpacingTokens.s16)
        )
    }
}