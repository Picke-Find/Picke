package com.picke.presentation.ui.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.resources.Res
import com.picke.resources.home_alarm
import com.picke.resources.ic_alarm
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object PickeAlarmButtonDimens {
    val badgeOffset = 4.dp
}

@Composable
fun PickeAlarmButton(
    hasNewNotice: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
    ) {
        BadgedBox(
            badge = {
                if (hasNewNotice) {
                    Badge(
                        modifier = Modifier.offset(
                            x = PickeAlarmButtonDimens.badgeOffset,
                            y = -PickeAlarmButtonDimens.badgeOffset
                        ),
                        containerColor = PickeTheme.colors.primary500
                    )
                }
            }
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_alarm),
                contentDescription = stringResource(Res.string.home_alarm),
                tint = Color.Unspecified
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PickeAlarmButtonPreview() {
    PickeTheme {
        Row {
            PickeAlarmButton(
                hasNewNotice = true,
                onClick = {}
            )
            PickeAlarmButton(
                hasNewNotice = false,
                onClick = {}
            )
        }
    }
}