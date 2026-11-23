package com.picke.presentation.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.picke.resources.Res
import com.picke.resources.pretendard_bold
import com.picke.resources.pretendard_extrabold
import com.picke.resources.pretendard_medium
import com.picke.resources.pretendard_regular
import com.picke.resources.pretendard_semibold
import org.jetbrains.compose.resources.Font

@Composable
actual fun rememberPretendardFontFamily(): FontFamily? = FontFamily(
    Font(Res.font.pretendard_regular, FontWeight.Normal),
    Font(Res.font.pretendard_medium, FontWeight.Medium),
    Font(Res.font.pretendard_semibold, FontWeight.SemiBold),
    Font(Res.font.pretendard_bold, FontWeight.Bold),
    Font(Res.font.pretendard_extrabold, FontWeight.ExtraBold)
)