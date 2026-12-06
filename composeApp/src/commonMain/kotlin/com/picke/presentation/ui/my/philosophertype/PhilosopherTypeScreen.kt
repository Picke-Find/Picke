package com.picke.presentation.ui.my.philosophertype

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.share.ContentSharer
import com.picke.presentation.share.rememberContentSharer
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarAction
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.component.ProfileImage
import com.picke.presentation.ui.component.ProfileImageKind
import com.picke.presentation.ui.component.dialog.ShareDialog
import com.picke.presentation.ui.my.philosophertype.component.PhilosopherTypeHeadline
import com.picke.presentation.ui.my.philosophertype.component.PhilosopherTypeMatchCard
import com.picke.presentation.ui.my.philosophertype.component.PhilosopherTypePreferenceReportCard
import com.picke.presentation.ui.my.philosophertype.component.PhilosopherTypeProfile
import com.picke.presentation.ui.my.philosophertype.component.PhilosopherTypeSkeleton
import com.picke.presentation.ui.my.philosophertype.component.PhilosopherTypeTraitCard
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherCardUiModel
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherMatchType
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTraitUiModel
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeLoadState
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeUiAction
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeUiEvent
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeUiState
import com.picke.presentation.ui.my.philosophertype.model.PreferenceReportUiModel
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.ic_share
import com.picke.resources.img_lock
import com.picke.resources.my_menu_philosopher
import com.picke.resources.my_philosopher_locked
import com.picke.resources.my_share
import com.picke.resources.philosopher_type_locked_message
import com.picke.resources.philosopher_type_match_title
import com.picke.resources.philosopher_type_report_title
import com.picke.resources.philosopher_type_trait_title
import com.picke.resources.share_link_copied
import com.picke.resources.toast_action_failed
import com.picke.resources.toast_load_failed
import com.picke.resources.top_app_bar_share
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private object PhilosopherTypeScreenDimens {
    val headerTopLineHeight = 3.dp
}

@Composable
fun PhilosopherTypeScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    contentSharer: ContentSharer = rememberContentSharer(),
    viewModel: PhilosopherTypeViewModel = koinViewModel(parameters = { parametersOf(contentSharer) })
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                PhilosopherTypeUiEvent.NavigateBack -> onNavigateBack()

                PhilosopherTypeUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))

                PhilosopherTypeUiEvent.ShowActionFailedToast -> toastState.show(getString(Res.string.toast_action_failed))

                PhilosopherTypeUiEvent.ShowLinkCopiedToast -> toastState.show(getString(Res.string.share_link_copied))
            }
        }
    }

    PhilosopherTypeContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun PhilosopherTypeContent(
    uiState: PhilosopherTypeUiState,
    onAction: (PhilosopherTypeUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val captureLayer = rememberGraphicsLayer()

    val backgroundColor = PickeTheme.colors.backgroundBeige
    val loadState = uiState.loadState

    LaunchedEffect(uiState.isShareCaptureRequested) {
        if (uiState.isShareCaptureRequested) {
            onAction(PhilosopherTypeUiAction.ShareCaptureReceive(captureLayer.toImageBitmap()))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        PickeTopAppBar(
            backgroundColor = backgroundColor,
            title = PickeTopAppBarTitle.Center(stringResource(Res.string.my_menu_philosopher)),
            onBackClick = { onAction(PhilosopherTypeUiAction.BackClick) },
            titleColor = PickeTheme.colors.textSubtler,
            actions = {
                PickeTopAppBarAction(
                    icon = Res.drawable.ic_share,
                    contentDescription = stringResource(Res.string.top_app_bar_share),
                    onClick = { onAction(PhilosopherTypeUiAction.ShareClick) },
                    enabled = loadState is PhilosopherTypeLoadState.Loaded
                )
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SpacingTokens.s16, vertical = SpacingTokens.s20),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s32)
        ) {
            when (loadState) {
                PhilosopherTypeLoadState.Loading -> PhilosopherTypeSkeleton()

                PhilosopherTypeLoadState.Locked -> {
                    PhilosopherTypeHeaderSection(philosopher = null)

                    PhilosopherTypeTraitSection(traits = null)
                }

                is PhilosopherTypeLoadState.Loaded -> {
                    val philosopherType = loadState.philosopherType

                    PhilosopherTypeHeaderSection(
                        philosopher = philosopherType.myPhilosopher,
                        modifier = Modifier.drawWithContent {
                            captureLayer.record { this@drawWithContent.drawContent() }
                            drawLayer(captureLayer)
                        }
                    )

                    PhilosopherTypeTraitSection(traits = philosopherType.traits)

                    PhilosopherTypePreferenceReportSection(preferenceReport = philosopherType.preferenceReport)

                    PhilosopherTypeMatchSection(
                        bestMatch = philosopherType.bestMatch,
                        worstMatch = philosopherType.worstMatch
                    )

                    PickeButton(
                        text = stringResource(Res.string.my_share),
                        onClick = { onAction(PhilosopherTypeUiAction.ShareClick) },
                        trailingIcon = Res.drawable.ic_share
                    )
                }

                PhilosopherTypeLoadState.LoadFailed -> PickeLoadFailedSection(modifier = Modifier.fillMaxWidth())
            }
        }
    }

    if (uiState.isShareDialogVisible) {
        ShareDialog(
            channels = uiState.shareChannels,
            onChannelClick = { channel ->
                onAction(PhilosopherTypeUiAction.ShareChannelClick(channel))
            },
            onDismiss = { onAction(PhilosopherTypeUiAction.ShareDismiss) }
        )
    }
}

@Composable
private fun PhilosopherTypeHeaderSection(
    philosopher: PhilosopherCardUiModel?,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(RadiusTokens.default)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PickeTheme.colors.surfaceBeigeDefault)
            .border(
                width = ComponentNumberTokens.borderWidthRegular,
                color = PickeTheme.colors.borderBeigeDefault,
                shape = shape
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(PhilosopherTypeScreenDimens.headerTopLineHeight)
                .background(PickeTheme.colors.borderPrimaryDefault)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SpacingTokens.s24, vertical = SpacingTokens.s16)
                .padding(vertical = SpacingTokens.s20),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s24),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (philosopher == null) {
                PhilosopherTypeHeadline(
                    label = stringResource(Res.string.my_menu_philosopher),
                    name = stringResource(Res.string.my_philosopher_locked),
                    nameColor = PickeTheme.colors.textDefault
                )

                ProfileImage(
                    imageUrl = null,
                    size = ComponentNumberTokens.avatarLg,
                    kind = ProfileImageKind.LOCKED,
                    defaultImageRes = Res.drawable.img_lock
                )

                Text(
                    text = stringResource(Res.string.philosopher_type_locked_message),
                    color = PickeTheme.colors.textDefault,
                    textAlign = TextAlign.Center,
                    style = PickeTheme.typography.bodySmSemiBold
                )
            } else {
                PhilosopherTypeProfile(
                    label = stringResource(Res.string.my_menu_philosopher),
                    philosopher = philosopher
                )
            }
        }
    }
}

@Composable
private fun PhilosopherTypeTraitSection(
    traits: List<PhilosopherTraitUiModel>?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
    ) {
        Text(
            text = stringResource(Res.string.philosopher_type_trait_title),
            color = PickeTheme.colors.colorTextBasic,
            style = PickeTheme.typography.bodyXsSemiBold
        )

        PhilosopherTypeTraitCard(traits = traits)
    }
}

@Composable
private fun PhilosopherTypePreferenceReportSection(
    preferenceReport: PreferenceReportUiModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
    ) {
        Text(
            text = stringResource(Res.string.philosopher_type_report_title),
            color = PickeTheme.colors.colorTextBasic,
            style = PickeTheme.typography.bodyXsSemiBold
        )

        PhilosopherTypePreferenceReportCard(preferenceReport = preferenceReport)
    }
}

@Composable
private fun PhilosopherTypeMatchSection(
    bestMatch: PhilosopherCardUiModel,
    worstMatch: PhilosopherCardUiModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)
    ) {
        Text(
            text = stringResource(Res.string.philosopher_type_match_title),
            color = PickeTheme.colors.colorTextBasic,
            style = PickeTheme.typography.bodyXsSemiBold
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
        ) {
            PhilosopherTypeMatchCard(
                philosopher = bestMatch,
                matchType = PhilosopherMatchType.BEST,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            PhilosopherTypeMatchCard(
                philosopher = worstMatch,
                matchType = PhilosopherMatchType.WORST,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun PhilosopherTypeContentPreview() {
    PickeTheme {
        PhilosopherTypeContent(
            uiState = PhilosopherTypeUiState(
                loadState = PhilosopherTypeLoadState.Loaded(DummyData.dummyPhilosopherType)
            ),
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PhilosopherTypeContentLockedPreview() {
    PickeTheme {
        PhilosopherTypeContent(
            uiState = PhilosopherTypeUiState(loadState = PhilosopherTypeLoadState.Locked),
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PhilosopherTypeContentLoadingPreview() {
    PickeTheme {
        PhilosopherTypeContent(
            uiState = PhilosopherTypeUiState(),
            onAction = {}
        )
    }
}