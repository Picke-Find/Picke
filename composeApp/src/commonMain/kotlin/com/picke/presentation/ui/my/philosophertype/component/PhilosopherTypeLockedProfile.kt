package com.picke.presentation.ui.my.philosophertype.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.component.ProfileImage
import com.picke.presentation.ui.component.ProfileImageKind
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.img_lock
import com.picke.resources.my_menu_philosopher
import com.picke.resources.my_philosopher_locked
import com.picke.resources.philosopher_type_locked_message
import org.jetbrains.compose.resources.stringResource

@Composable
fun PhilosopherTypeLockedProfile(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s24),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PhilosopherTypeHeadline(
            label = stringResource(Res.string.my_menu_philosopher),
            name = stringResource(Res.string.my_philosopher_locked),
            nameColor = PickeTheme.colors.textDefault
        )

        ProfileImage(
            imageUrl = null,
            size = ComponentNumberTokens.avatarLg,
            kind = ProfileImageKind.LOCKED,
            defaultImageRes = Res.drawable.img_lock
        )

        Text(
            text = stringResource(Res.string.philosopher_type_locked_message),
            color = PickeTheme.colors.textDefault,
            textAlign = TextAlign.Center,
            style = PickeTheme.typography.bodySmSemiBold
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PhilosopherTypeLockedProfilePreview() {
    PickeTheme {
        PhilosopherTypeLockedProfile(modifier = Modifier.padding(SpacingTokens.s16))
    }
}