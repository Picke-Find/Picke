package com.picke.presentation.ui.perspective.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.component.ProfileImage
import com.picke.presentation.ui.component.ProfileImageKind
import com.picke.presentation.ui.perspective.model.PerspectiveVoteOptionUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.presentation.util.formatRate
import com.picke.resources.Res
import com.picke.resources.comment_vote_rate
import org.jetbrains.compose.resources.stringResource

private object PerspectiveStatsOptionDimens {
    val width = 70.dp
}

@Composable
fun PerspectiveStatsOption(
    option: PerspectiveVoteOptionUiModel,
    modifier: Modifier = Modifier,
    isImageVisible: Boolean = true
) {
    Column(
        modifier = modifier.width(PerspectiveStatsOptionDimens.width),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isImageVisible) {
            ProfileImage(
                imageUrl = option.imageUrl,
                size = ComponentNumberTokens.avatarMd,
                kind = ProfileImageKind.PHILOSOPHER
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = option.title,
                color = PickeTheme.colors.textSubtler,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                style = PickeTheme.typography.captionMdMedium
            )
            Text(
                text = stringResource(Res.string.comment_vote_rate, formatRate(option.ratio)),
                color = PickeTheme.colors.textSubtler,
                style = PickeTheme.typography.bodyXxsSemiBold
            )
        }
    }
}

@Preview(name = "이미지 있음", showBackground = true)
@Composable
private fun PerspectiveStatsOptionPreview() {
    PickeTheme {
        PerspectiveStatsOption(option = DummyData.dummyVoteOptions.first())
    }
}

@Preview(name = "이미지 없음", showBackground = true)
@Composable
private fun PerspectiveStatsOptionNoImagePreview() {
    PickeTheme {
        PerspectiveStatsOption(
            option = DummyData.dummyVoteOptions.first(),
            isImageVisible = false
        )
    }
}