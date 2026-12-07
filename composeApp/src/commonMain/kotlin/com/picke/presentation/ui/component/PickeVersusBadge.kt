package com.picke.presentation.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.resources.Res
import com.picke.resources.vote_versus
import org.jetbrains.compose.resources.stringResource

enum class PickeVersusBadgeSize(val size: Dp) {
    SMALL(28.dp),
    LARGE(40.dp)
}

@Composable
fun PickeVersusBadge(
    modifier: Modifier = Modifier,
    size: PickeVersusBadgeSize = PickeVersusBadgeSize.SMALL
) {
    val textStyle = when (size) {
        PickeVersusBadgeSize.SMALL -> PickeTheme.typography.captionMdSemiBold
        PickeVersusBadgeSize.LARGE -> PickeTheme.typography.bodySmSemiBold
    }

    Surface(
        modifier = modifier.size(size.size),
        shape = CircleShape,
        color = PickeTheme.colors.secondary200
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(Res.string.vote_versus),
                color = PickeTheme.colors.colorTextBasic,
                style = textStyle
            )
        }
    }
}

@Preview(name = "작게", showBackground = true)
@Composable
private fun PickeVersusBadgePreview() {
    PickeTheme {
        PickeVersusBadge()
    }
}

@Preview(name = "크게", showBackground = true)
@Composable
private fun PickeVersusBadgeLargePreview() {
    PickeTheme {
        PickeVersusBadge(size = PickeVersusBadgeSize.LARGE)
    }
}