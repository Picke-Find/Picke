package com.picke.presentation.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

data class PickeTypography(
    val displayLg: TextStyle,
    val displayMd: TextStyle,

    val headingXl: TextStyle,
    val headingXlBold: TextStyle,
    val headingLg: TextStyle,
    val headingMd: TextStyle,
    val headingSm: TextStyle,
    val headingXs: TextStyle,

    val bodyLgRegular: TextStyle,
    val bodyLgMedium: TextStyle,
    val bodyLgSemiBold: TextStyle,
    val bodyLgBold: TextStyle,

    val bodyMdMedium: TextStyle,
    val bodyMdSemiBold: TextStyle,
    val bodyMdBold: TextStyle,

    val bodySmRegular: TextStyle,
    val bodySmMedium: TextStyle,
    val bodySmSemiBold: TextStyle,

    val bodyXsRegular: TextStyle,
    val bodyXsMedium: TextStyle,
    val bodyXsSemiBold: TextStyle,

    val bodyXxsRegular: TextStyle,
    val bodyXxsMedium: TextStyle,
    val bodyXxsSemiBold: TextStyle,

    val captionLgRegular: TextStyle,
    val captionLgMedium: TextStyle,
    val captionLgSemiBold: TextStyle,
    val captionLgBold: TextStyle,

    val captionMdRegular: TextStyle,
    val captionMdMedium: TextStyle,
    val captionMdSemiBold: TextStyle,
    val captionMdBold: TextStyle,

    val captionSmRegular: TextStyle,
    val captionSmMedium: TextStyle,
    val captionSmSemiBold: TextStyle,
    val captionSmBold: TextStyle
)

private val LineHeightHeading = 1.3.em
private val LineHeightBodyLarge = 1.5.em
private val LineHeightBodySmall = 1.4.em

fun pickeTypography(fontFamily: FontFamily): PickeTypography {
    fun style(
        fontSize: TextUnit,
        fontWeight: FontWeight,
        lineHeight: TextUnit
    ) = TextStyle(
        fontSize = fontSize,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = 0.sp,
        lineHeight = lineHeight
    )

    return PickeTypography(
        displayLg = style(40.sp, FontWeight.ExtraBold, LineHeightHeading),
        displayMd = style(30.sp, FontWeight.SemiBold, LineHeightHeading),

        headingXl = style(24.sp, FontWeight.SemiBold, LineHeightHeading),
        headingXlBold = style(24.sp, FontWeight.Bold, LineHeightHeading),
        headingLg = style(20.sp, FontWeight.SemiBold, LineHeightHeading),
        headingMd = style(18.sp, FontWeight.SemiBold, LineHeightHeading),
        headingSm = style(16.sp, FontWeight.SemiBold, LineHeightHeading),
        headingXs = style(14.sp, FontWeight.SemiBold, LineHeightHeading),

        bodyLgRegular = style(16.sp, FontWeight.Normal, LineHeightBodyLarge),
        bodyLgMedium = style(16.sp, FontWeight.Medium, LineHeightBodyLarge),
        bodyLgSemiBold = style(16.sp, FontWeight.SemiBold, LineHeightBodyLarge),
        bodyLgBold = style(16.sp, FontWeight.Bold, LineHeightBodyLarge),

        bodyMdMedium = style(15.sp, FontWeight.Medium, LineHeightBodyLarge),
        bodyMdSemiBold = style(15.sp, FontWeight.SemiBold, LineHeightBodyLarge),
        bodyMdBold = style(15.sp, FontWeight.Bold, LineHeightBodyLarge),

        bodySmRegular = style(14.sp, FontWeight.Normal, LineHeightBodySmall),
        bodySmMedium = style(14.sp, FontWeight.Medium, LineHeightBodySmall),
        bodySmSemiBold = style(14.sp, FontWeight.SemiBold, LineHeightBodySmall),

        bodyXsRegular = style(13.sp, FontWeight.Normal, LineHeightBodySmall),
        bodyXsMedium = style(13.sp, FontWeight.Medium, LineHeightBodySmall),
        bodyXsSemiBold = style(13.sp, FontWeight.SemiBold, LineHeightBodySmall),

        bodyXxsRegular = style(12.sp, FontWeight.Normal, LineHeightBodySmall),
        bodyXxsMedium = style(12.sp, FontWeight.Medium, LineHeightBodySmall),
        bodyXxsSemiBold = style(12.sp, FontWeight.SemiBold, LineHeightBodySmall),

        captionLgRegular = style(12.sp, FontWeight.Normal, LineHeightBodySmall),
        captionLgMedium = style(12.sp, FontWeight.Medium, LineHeightBodySmall),
        captionLgSemiBold = style(12.sp, FontWeight.SemiBold, LineHeightBodySmall),
        captionLgBold = style(12.sp, FontWeight.Bold, LineHeightBodySmall),

        captionMdRegular = style(11.sp, FontWeight.Normal, LineHeightBodySmall),
        captionMdMedium = style(11.sp, FontWeight.Medium, LineHeightBodySmall),
        captionMdSemiBold = style(11.sp, FontWeight.SemiBold, LineHeightBodySmall),
        captionMdBold = style(11.sp, FontWeight.Bold, LineHeightBodySmall),

        captionSmRegular = style(10.sp, FontWeight.Normal, LineHeightBodySmall),
        captionSmMedium = style(10.sp, FontWeight.Medium, LineHeightBodySmall),
        captionSmSemiBold = style(10.sp, FontWeight.SemiBold, LineHeightBodySmall),
        captionSmBold = style(10.sp, FontWeight.Bold, LineHeightBodySmall)
    )
}

val LocalPickeTypography = staticCompositionLocalOf { pickeTypography(FontFamily.Default) }