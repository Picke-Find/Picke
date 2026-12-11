package com.picke.presentation.ui.classroom.classmyopinion.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.classroom.classmyopinion.model.ClassMyCommentUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.class_my_opinion_reply_author
import com.picke.resources.ic_reply
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ClassMyCommentCard(
    comment: ClassMyCommentUiModel,
    authorName: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(RadiusTokens.default)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(color = PickeTheme.colors.cardBaseBackgroundDefault, shape = shape)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.cardBaseBorderDefault,
                shape = shape
            )
            .padding(SpacingTokens.s16),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
    ) {
        Text(
            text = comment.perspectiveTitle,
            modifier = Modifier
                .fillMaxWidth()
                .background(color = PickeTheme.colors.colorSurfaceBeigeDark, shape = shape)
                .padding(SpacingTokens.s12),
            color = PickeTheme.colors.textMuted,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
            style = PickeTheme.typography.bodyXxsSemiBold
        )

        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s4)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s4),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_reply),
                    contentDescription = null,
                    modifier = Modifier.size(ComponentNumberTokens.iconXs),
                    tint = PickeTheme.colors.textPrimary
                )
                Text(
                    text = stringResource(Res.string.class_my_opinion_reply_author, authorName),
                    color = PickeTheme.colors.textPrimary,
                    style = PickeTheme.typography.captionLgSemiBold
                )
            }

            Text(
                text = comment.content,
                color = PickeTheme.colors.textBody,
                style = PickeTheme.typography.bodyXsRegular
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ClassMyCommentCardPreview() {
    PickeTheme {
        ClassMyCommentCard(
            comment = DummyData.dummyClassMyComments.first(),
            authorName = "민지"
        )
    }
}