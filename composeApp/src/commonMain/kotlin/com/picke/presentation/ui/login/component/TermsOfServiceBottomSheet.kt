package com.picke.presentation.ui.login.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.my.setting.policy.PolicyViewerHost
import com.picke.presentation.ui.my.setting.policy.model.PolicyDocument
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.app_name
import com.picke.resources.ic_arrow_right_a
import com.picke.resources.ic_check
import com.picke.resources.logo_picke
import com.picke.resources.terms_sheet_agree
import com.picke.resources.terms_sheet_description
import com.picke.resources.terms_sheet_required_privacy
import com.picke.resources.terms_sheet_required_terms
import com.picke.resources.terms_sheet_title
import com.picke.resources.terms_sheet_view_detail
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object TermsOfServiceBottomSheetDimens {
    val sheetCornerRadius = 20.dp
    val dragHandleWidth = 40.dp
    val dragHandleHeight = 4.dp
    val logoSize = 58.dp
    val itemCornerRadius = 8.dp
    val checkboxSize = 24.dp
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermsOfServiceBottomSheet(
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { it != SheetValue.Hidden }
    )
    var isServiceTermsAgreed by rememberSaveable { mutableStateOf(false) }
    var isPrivacyPolicyAgreed by rememberSaveable { mutableStateOf(false) }

    val isAllAgreed = isServiceTermsAgreed && isPrivacyPolicyAgreed

    PolicyViewerHost { openPolicy ->
        ModalBottomSheet(
            onDismissRequest = {},
            modifier = modifier,
            sheetState = sheetState,
            shape = RoundedCornerShape(
                topStart = TermsOfServiceBottomSheetDimens.sheetCornerRadius,
                topEnd = TermsOfServiceBottomSheetDimens.sheetCornerRadius
            ),
            containerColor = PickeTheme.colors.surfaceBeigeDefault,
            dragHandle = { TermsSheetDragHandle() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SpacingTokens.s24)
                    .padding(top = SpacingTokens.s20)
                    .navigationBarsPadding()
                    .padding(bottom = SpacingTokens.s16),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .border(
                            width = ComponentNumberTokens.borderWidthRegular,
                            color = PickeTheme.colors.gray50,
                            shape = RoundedCornerShape(RadiusTokens.max)
                        )
                        .background(
                            color = PickeTheme.colors.backgroundBeige,
                            shape = RoundedCornerShape(RadiusTokens.max)
                        )
                        .padding(SpacingTokens.s8),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(Res.drawable.logo_picke),
                        contentDescription = stringResource(Res.string.app_name),
                        modifier = Modifier.size(TermsOfServiceBottomSheetDimens.logoSize),
                        colorFilter = ColorFilter.tint(PickeTheme.colors.primary600)
                    )
                }

                Spacer(modifier = Modifier.height(SpacingTokens.s24))
                Text(
                    text = stringResource(Res.string.terms_sheet_title),
                    color = PickeTheme.colors.textDefault,
                    style = PickeTheme.typography.headingMd
                )

                Spacer(modifier = Modifier.height(SpacingTokens.s8))
                Text(
                    text = stringResource(Res.string.terms_sheet_description),
                    color = PickeTheme.colors.textMuted,
                    textAlign = TextAlign.Center,
                    style = PickeTheme.typography.bodySmRegular
                )

                Spacer(modifier = Modifier.height(SpacingTokens.s32))

                Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)) {
                    TermsItem(
                        text = stringResource(Res.string.terms_sheet_required_terms),
                        isAgreed = isServiceTermsAgreed,
                        onToggle = { isServiceTermsAgreed = !isServiceTermsAgreed },
                        onViewDetail = { openPolicy(PolicyDocument.TERMS_OF_SERVICE) }
                    )
                    TermsItem(
                        text = stringResource(Res.string.terms_sheet_required_privacy),
                        isAgreed = isPrivacyPolicyAgreed,
                        onToggle = { isPrivacyPolicyAgreed = !isPrivacyPolicyAgreed },
                        onViewDetail = { openPolicy(PolicyDocument.PRIVACY_POLICY) }
                    )
                }

                Spacer(modifier = Modifier.height(SpacingTokens.s32))
                PickeButton(
                    text = stringResource(Res.string.terms_sheet_agree),
                    onClick = onConfirm,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = isAllAgreed
                )
            }
        }
    }
}

@Composable
private fun TermsSheetDragHandle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = SpacingTokens.s12, bottom = SpacingTokens.s8),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(
                    width = TermsOfServiceBottomSheetDimens.dragHandleWidth,
                    height = TermsOfServiceBottomSheetDimens.dragHandleHeight
                )
                .background(
                    color = PickeTheme.colors.gray100,
                    shape = RoundedCornerShape(RadiusTokens.default)
                )
        )
    }
}

@Composable
private fun TermsItem(
    text: String,
    isAgreed: Boolean,
    onToggle: () -> Unit,
    onViewDetail: () -> Unit,
    modifier: Modifier = Modifier
) {
    val itemShape = RoundedCornerShape(TermsOfServiceBottomSheetDimens.itemCornerRadius)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(color = PickeTheme.colors.surfaceBeigeSubtle, shape = itemShape)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.gray100,
                shape = itemShape
            )
            .clip(itemShape)
            .clickable(onClick = onToggle)
            .padding(SpacingTokens.s16),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(TermsOfServiceBottomSheetDimens.checkboxSize)
                .clip(CircleShape)
                .background(
                    if (isAgreed) {
                        PickeTheme.colors.buttonPrimaryBackgroundDefault
                    } else {
                        PickeTheme.colors.buttonPrimaryBackgroundDisabled
                    }
                )
                .border(
                    width = ComponentNumberTokens.borderWidthRegular,
                    color = if (isAgreed) {
                        PickeTheme.colors.borderBeigeDefault
                    } else {
                        PickeTheme.colors.borderBeigeDisabled
                    },
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isAgreed) {
                Icon(
                    painter = painterResource(Res.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(ComponentNumberTokens.iconXs),
                    tint = PickeTheme.colors.textInverse
                )
            }
        }

        Spacer(modifier = Modifier.width(SpacingTokens.s12))
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            color = PickeTheme.colors.textDefault,
            style = PickeTheme.typography.bodySmRegular
        )
        Icon(
            painter = painterResource(Res.drawable.ic_arrow_right_a),
            contentDescription = stringResource(Res.string.terms_sheet_view_detail),
            modifier = Modifier
                .size(ComponentNumberTokens.iconMd)
                .clickable(interactionSource = null, indication = null, onClick = onViewDetail),
            tint = PickeTheme.colors.textDefault
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun TermsOfServiceBottomSheetPreview() {
    PickeTheme {
        TermsOfServiceBottomSheet(onConfirm = {})
    }
}