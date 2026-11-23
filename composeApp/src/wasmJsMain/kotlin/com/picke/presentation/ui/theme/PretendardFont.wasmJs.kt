package com.picke.presentation.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.picke.resources.Res
import com.picke.resources.pretendard_bold
import com.picke.resources.pretendard_extrabold
import com.picke.resources.pretendard_medium
import com.picke.resources.pretendard_regular
import com.picke.resources.pretendard_semibold
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.preloadFont

@OptIn(ExperimentalResourceApi::class)
@Composable
actual fun rememberPretendardFontFamily(): FontFamily? {
    val regular by preloadFont(Res.font.pretendard_regular, FontWeight.Normal)
    val medium by preloadFont(Res.font.pretendard_medium, FontWeight.Medium)
    val semiBold by preloadFont(Res.font.pretendard_semibold, FontWeight.SemiBold)
    val bold by preloadFont(Res.font.pretendard_bold, FontWeight.Bold)
    val extraBold by preloadFont(Res.font.pretendard_extrabold, FontWeight.ExtraBold)

    return remember(regular, medium, semiBold, bold, extraBold) {
        val fonts = listOfNotNull(regular, medium, semiBold, bold, extraBold)
        if (fonts.size == 5) FontFamily(fonts) else null
    }
}