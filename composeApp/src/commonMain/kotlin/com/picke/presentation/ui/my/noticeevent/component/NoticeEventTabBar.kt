package com.picke.presentation.ui.my.noticeevent.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.picke.presentation.ui.component.PickeTabBar
import com.picke.presentation.ui.my.noticeevent.model.NoticeEventTab
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.resources.Res
import com.picke.resources.notice_event_tab_event
import com.picke.resources.notice_event_tab_notice
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun NoticeEventTabBar(
    selectedTab: NoticeEventTab,
    onTabSelect: (NoticeEventTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabTitles = NoticeEventTab.entries.map { stringResource(it.titleRes()) }

    PickeTabBar(
        tabs = tabTitles,
        selectedTabIndex = selectedTab.ordinal,
        onTabSelected = { index -> onTabSelect(NoticeEventTab.entries[index]) },
        modifier = modifier
    )
}

private fun NoticeEventTab.titleRes(): StringResource = when (this) {
    NoticeEventTab.NOTICE -> Res.string.notice_event_tab_notice
    NoticeEventTab.EVENT -> Res.string.notice_event_tab_event
}

@Preview(showBackground = true)
@Composable
private fun NoticeEventTabBarPreview() {
    PickeTheme {
        NoticeEventTabBar(
            selectedTab = NoticeEventTab.NOTICE,
            onTabSelect = {}
        )
    }
}