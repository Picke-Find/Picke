package com.picke.presentation.ui.my.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.component.ProfileImage
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.my_user_tag
import org.jetbrains.compose.resources.stringResource

private object MyProfileInfoDimens {
    val imageSize = 52.dp
}

@Composable
fun MyProfileInfo(
    nickname: String,
    userTag: String,
    imageUrl: String?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileImage(
            imageUrl = imageUrl,
            size = MyProfileInfoDimens.imageSize,
            backgroundColor = PickeTheme.colors.colorSurfaceBeigeDarker
        )

        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s2)) {
            Text(
                text = nickname,
                color = PickeTheme.colors.colorTextBasic,
                style = PickeTheme.typography.headingSm
            )
            Text(
                text = stringResource(Res.string.my_user_tag, userTag),
                color = PickeTheme.colors.textMuted,
                style = PickeTheme.typography.bodyXsRegular
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MyProfileInfoPreview() {
    PickeTheme {
        MyProfileInfo(
            nickname = "닉네임",
            userTag = "picke123",
            imageUrl = null
        )
    }
}