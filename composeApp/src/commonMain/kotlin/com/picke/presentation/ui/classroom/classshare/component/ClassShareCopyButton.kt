package com.picke.presentation.ui.classroom.classshare.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.class_share_copy_code
import com.picke.resources.ic_copy
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ClassShareCopyButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(RadiusTokens.default)

    Box(
        modifier = modifier
            .size(ComponentNumberTokens.buttonPrimaryLargeHeight)
            .clip(shape)
            .background(PickeTheme.colors.cardBaseBackgroundDefault)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.colorElementPrimaryLight,
                shape = shape
            )
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_copy),
            contentDescription = stringResource(Res.string.class_share_copy_code),
            modifier = Modifier.size(ComponentNumberTokens.iconMd),
            tint = PickeTheme.colors.textPrimary
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ClassShareCopyButtonPreview() {
    PickeTheme {
        ClassShareCopyButton(
            onClick = {},
            modifier = Modifier.padding(SpacingTokens.s16)
        )
    }
}