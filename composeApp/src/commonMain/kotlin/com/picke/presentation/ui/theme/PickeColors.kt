package com.picke.presentation.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.picke.presentation.ui.theme.tokens.BrandColorTokens
import com.picke.presentation.ui.theme.tokens.ComponentColorTokens
import com.picke.presentation.ui.theme.tokens.ModeColorTokens
import com.picke.presentation.ui.theme.tokens.PrimitiveColorTokens
import com.picke.presentation.ui.theme.tokens.SemanticColorTokens

class PickeColors {
    // Text
    val textDefault: Color = SemanticColorTokens.textDefault
    val textSubtle: Color = SemanticColorTokens.textSubtle
    val textSubtler: Color = SemanticColorTokens.textSubtler
    val textBody: Color = SemanticColorTokens.textBody
    val textMuted: Color = SemanticColorTokens.textMuted
    val textInverse: Color = SemanticColorTokens.textInverse
    val textPrimary: Color = SemanticColorTokens.textPrimary
    val textSecondary: Color = SemanticColorTokens.textSecondary
    val textError: Color = SemanticColorTokens.textError

    // Border
    val borderBeigeDefault: Color = SemanticColorTokens.borderBeigeDefault
    val borderBeigeSelected: Color = SemanticColorTokens.borderBeigeSelected
    val borderBeigeDisabled: Color = SemanticColorTokens.borderBeigeDisabled
    val borderBeigeFocus: Color = SemanticColorTokens.borderBeigeFocus
    val borderSecondarySelected: Color = SemanticColorTokens.borderSecondarySelected
    val borderPrimaryDefault: Color = SemanticColorTokens.borderPrimaryDefault
    val borderErrorDefault: Color = SemanticColorTokens.borderErrorDefault
    val borderGrayDefault: Color = SemanticColorTokens.borderGrayDefault
    val borderGraySubtle: Color = SemanticColorTokens.borderGraySubtle

    // Surface
    val surfaceBeigeDefault: Color = SemanticColorTokens.surfaceBeigeDefault
    val surfaceBeigeSubtle: Color = SemanticColorTokens.surfaceBeigeSubtle
    val surfaceBeigeStrong: Color = SemanticColorTokens.surfaceBeigeStrong
    val surfacePrimaryDefault: Color = SemanticColorTokens.surfacePrimaryDefault
    val surfacePrimarySubtle: Color = SemanticColorTokens.surfacePrimarySubtle

    // Background
    val backgroundDefault: Color = SemanticColorTokens.backgroundDefault
    val backgroundSubtle: Color = SemanticColorTokens.backgroundSubtle
    val backgroundSubtler: Color = SemanticColorTokens.backgroundSubtler
    val backgroundBeige: Color = SemanticColorTokens.backgroundBeige

    // Icon
    val iconGrayDefault: Color = SemanticColorTokens.iconGrayDefault
    val iconGraySubtle: Color = SemanticColorTokens.iconGraySubtle
    val iconGrayInverse: Color = SemanticColorTokens.iconGrayInverse
    val iconPrimaryDefault: Color = SemanticColorTokens.iconPrimaryDefault

    // Action
    val actionPrimaryDisabled: Color = SemanticColorTokens.actionPrimaryDisabled

    // Component — Avatar
    val avatarBackround: Color = ComponentColorTokens.avatarBackround

    // Component — Button
    val buttonPrimaryBackgroundDefault: Color = ComponentColorTokens.buttonPrimaryBackgroundDefault
    val buttonPrimaryBackgroundPressed: Color = ComponentColorTokens.buttonPrimaryBackgroundPressed
    val buttonPrimaryBackgroundDisabled: Color = ComponentColorTokens.buttonPrimaryBackgroundDisabled
    val buttonPrimaryTextDefault: Color = ComponentColorTokens.buttonPrimaryTextDefault
    val buttonSecondaryBackgroundDefault: Color = ComponentColorTokens.buttonSecondaryBackgroundDefault
    val buttonSecondaryBackgroundPressed: Color = ComponentColorTokens.buttonSecondaryBackgroundPressed
    val buttonSecondaryTextDefault: Color = ComponentColorTokens.buttonSecondaryTextDefault
    val buttonIconBackgroundDefault: Color = ComponentColorTokens.buttonIconBackgroundDefault
    val buttonIconBackgroundDisabled: Color = ComponentColorTokens.buttonIconBackgroundDisabled

    // Component — Input
    val inputTextfieldBackgroundDefault: Color = ComponentColorTokens.inputTextfieldBackgroundDefault
    val inputTextfieldBackgroundDisabled: Color = ComponentColorTokens.inputTextfieldBackgroundDisabled
    val inputTextfieldBorderDefault: Color = ComponentColorTokens.inputTextfieldBorderDefault
    val inputTextfieldBorderFocus: Color = ComponentColorTokens.inputTextfieldBorderFocus
    val inputTextfieldBorderError: Color = ComponentColorTokens.inputTextfieldBorderError
    val inputTextfieldTextDefault: Color = ComponentColorTokens.inputTextfieldTextDefault
    val inputTextfieldTextFocus: Color = ComponentColorTokens.inputTextfieldTextFocus
    val inputTextfieldTextError: Color = ComponentColorTokens.inputTextfieldTextError

    // Component — Badge
    val badgeFilledBackground: Color = ComponentColorTokens.badgeFilledBackground
    val badgeFilledText: Color = ComponentColorTokens.badgeFilledText
    val badgePrimaryBackground: Color = ComponentColorTokens.badgePrimaryBackground
    val badgePrimaryText: Color = ComponentColorTokens.badgePrimaryText
    val badgeOutlineBackground: Color = ComponentColorTokens.badgeOutlineBackground
    val badgeOutlineBorder: Color = ComponentColorTokens.badgeOutlineBorder
    val badgeOutlineText: Color = ComponentColorTokens.badgeOutlineText
    val cardGrayBackgroundDefault: Color = ComponentColorTokens.cardGrayBackgroundDefault
    val cardBaseBackgroundDefault: Color = ComponentColorTokens.cardBaseBackgroundDefault
    val cardBaseBorderDefault: Color = ComponentColorTokens.cardBaseBorderDefault
    val cardBaseTextTitle: Color = ComponentColorTokens.cardBaseTextTitle
    val cardBaseTextDecription: Color = ComponentColorTokens.cardBaseTextDecription
    val cardBaseTextBody: Color = ComponentColorTokens.cardBaseTextBody
    val cardOpinionBackgroundDefault: Color = ComponentColorTokens.cardOpinionBackgroundDefault
    val checkboxBackgroundDefault: Color = ComponentColorTokens.checkboxBackgroundDefault
    val checkboxBackgroundSelected: Color = ComponentColorTokens.checkboxBackgroundSelected
    val checkboxBorderDefault: Color = ComponentColorTokens.checkboxBorderDefault
    val checkboxBorderSelected: Color = ComponentColorTokens.checkboxBorderSelected
    val toggleTrackOn: Color = ComponentColorTokens.toggleTrackOn
    val toggleTrackOff: Color = ComponentColorTokens.toggleTrackOff
    val toggleThumbDefault: Color = ComponentColorTokens.toggleThumbDefault

    // Brand palette — colors not covered by semantic tokens
    val primary50: Color = BrandColorTokens.primary50
    val primary100: Color = BrandColorTokens.primary100
    val primary300: Color = BrandColorTokens.primary300
    val primary500: Color = BrandColorTokens.primary500
    val primary600: Color = BrandColorTokens.primary600
    val primary700: Color = BrandColorTokens.primary700
    val primary800: Color = BrandColorTokens.primary800
    val primary900: Color = BrandColorTokens.primary900
    val secondary50: Color = BrandColorTokens.secondary50
    val secondary100: Color = BrandColorTokens.secondary100
    val secondary200: Color = BrandColorTokens.secondary200
    val secondary300: Color = BrandColorTokens.secondary300
    val secondary500: Color = BrandColorTokens.secondary500
    val secondary700: Color = BrandColorTokens.secondary700
    val gray50: Color = BrandColorTokens.gray50
    val gray100: Color = BrandColorTokens.gray100
    val gray200: Color = BrandColorTokens.gray200
    val gray300: Color = BrandColorTokens.gray300
    val gray400: Color = BrandColorTokens.gray400
    val gray500: Color = BrandColorTokens.gray500
    val gray600: Color = BrandColorTokens.gray600
    val gray700: Color = BrandColorTokens.gray700
    val gray800: Color = BrandColorTokens.gray800
    val gray900: Color = BrandColorTokens.gray900
    val beige50: Color = BrandColorTokens.beige50
    val beige100: Color = BrandColorTokens.beige100
    val beige200: Color = BrandColorTokens.beige200
    val beige300: Color = BrandColorTokens.beige300
    val beige400: Color = BrandColorTokens.beige400
    val beige500: Color = BrandColorTokens.beige500
    val beige600: Color = BrandColorTokens.beige600
    val beige700: Color = BrandColorTokens.beige700
    val beige800: Color = BrandColorTokens.beige800
    val beige900: Color = BrandColorTokens.beige900
    val errorDefault: Color = BrandColorTokens.errorDefault
    val warningDefault: Color = BrandColorTokens.warningDefault

    // Mode
    val colorBackgroundWhite: Color = ModeColorTokens.colorBackgroundWhite
    val colorSurfaceWhite: Color = ModeColorTokens.colorSurfaceWhite
    val colorSurfaceBeigeDark: Color = ModeColorTokens.colorSurfaceBeigeDark
    val colorSurfaceBeigeDarker: Color = ModeColorTokens.colorSurfaceBeigeDarker
    val colorSurfacePrimaryLight: Color = ModeColorTokens.colorSurfacePrimaryLight
    val colorBorderGray: Color = ModeColorTokens.colorBorderGray
    val colorBorderGrayDark: Color = ModeColorTokens.colorBorderGrayDark
    val colorBorderPrimaryLight: Color = ModeColorTokens.colorBorderPrimaryLight
    val colorBorderPrimary: Color = ModeColorTokens.colorBorderPrimary
    val colorBorderSecondary: Color = ModeColorTokens.colorBorderSecondary
    val colorBorderBeige: Color = ModeColorTokens.colorBorderBeige
    val colorBorderBeigeDark: Color = ModeColorTokens.colorBorderBeigeDark
    val colorDividerBeige: Color = ModeColorTokens.colorDividerBeige
    val colorDividerGray: Color = ModeColorTokens.colorDividerGray
    val colorTextBasic: Color = ModeColorTokens.colorTextBasic
    val colorTextBody: Color = ModeColorTokens.colorTextBody
    val colorTextMuted: Color = ModeColorTokens.colorTextMuted
    val colorTextFaint: Color = ModeColorTokens.colorTextFaint
    val colorTextDisabled: Color = ModeColorTokens.colorTextDisabled
    val colorTextInverse: Color = ModeColorTokens.colorTextInverse
    val colorTextPrimary: Color = ModeColorTokens.colorTextPrimary
    val colorIconInverse: Color = ModeColorTokens.colorIconInverse
    val colorIconPrimary: Color = ModeColorTokens.colorIconPrimary
    val colorElementWhite: Color = ModeColorTokens.colorElementWhite
    val colorElementPrimary: Color = ModeColorTokens.colorElementPrimary
    val colorElementPrimaryLight: Color = ModeColorTokens.colorElementPrimaryLight
    val colorElementPrimaryLighter: Color = ModeColorTokens.colorElementPrimaryLighter
    val colorElementBeige: Color = ModeColorTokens.colorElementBeige
    val colorElementBeigeLight: Color = ModeColorTokens.colorElementBeigeLight
    val colorElementBeigeLighter: Color = ModeColorTokens.colorElementBeigeLighter
    val colorElementGray: Color = ModeColorTokens.colorElementGray
    val colorElementGrayDark: Color = ModeColorTokens.colorElementGrayDark
    val colorElementGrayDarker: Color = ModeColorTokens.colorElementGrayDarker
    val colorButtonPrimaryFill: Color = ModeColorTokens.colorButtonPrimaryFill
    val colorButtonSecondaryFill: Color = ModeColorTokens.colorButtonSecondaryFill
    val colorButtonSecondaryFillDisabled: Color = ModeColorTokens.colorButtonSecondaryFillDisabled

    // Primitive palette
    val colorDanger50: Color = PrimitiveColorTokens.colorDanger50
    val colorDanger500: Color = PrimitiveColorTokens.colorDanger500
    val colorDanger600: Color = PrimitiveColorTokens.colorDanger600
}

val LocalPickeColors = staticCompositionLocalOf { PickeColors() }