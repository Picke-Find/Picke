package com.picke.presentation.ui.sharedphilosophertype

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.my.philosophertype.component.PhilosopherTypeMatchCard
import com.picke.presentation.ui.my.philosophertype.component.PhilosopherTypePreferenceReportCard
import com.picke.presentation.ui.my.philosophertype.component.PhilosopherTypeProfile
import com.picke.presentation.ui.my.philosophertype.component.PhilosopherTypeSkeleton
import com.picke.presentation.ui.my.philosophertype.component.PhilosopherTypeTraitCard
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherCardUiModel
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherMatchType
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTraitUiModel
import com.picke.presentation.ui.my.philosophertype.model.PreferenceReportUiModel
import com.picke.presentation.ui.sharedphilosophertype.model.SharedPhilosopherTypeUiAction
import com.picke.presentation.ui.sharedphilosophertype.model.SharedPhilosopherTypeUiEvent
import com.picke.presentation.ui.sharedphilosophertype.model.SharedPhilosopherTypeUiState
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.ComponentNumberTokens
import com.picke.presentation.ui.theme.tokens.RadiusTokens
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.philosopher_type_match_title
import com.picke.resources.philosopher_type_report_title
import com.picke.resources.philosopher_type_trait_title
import com.picke.resources.shared_philosopher_type_my_button
import com.picke.resources.shared_philosopher_type_title
import com.picke.resources.toast_load_failed
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object SharedPhilosopherTypeScreenDimens {
    val headerTopLineHeight = 3.dp
}

@Composable
fun SharedPhilosopherTypeScreen(
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SharedPhilosopherTypeViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                SharedPhilosopherTypeUiEvent.NavigateBack -> onNavigateBack()

                SharedPhilosopherTypeUiEvent.NavigateToHome -> onNavigateToHome()

                SharedPhilosopherTypeUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))
            }
        }
    }

    SharedPhilosopherTypeContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun SharedPhilosopherTypeContent(
    uiState: SharedPhilosopherTypeUiState,
    onAction: (SharedPhilosopherTypeUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige
    val philosopherType = uiState.philosopherType

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PickeTopAppBar(
            backgroundColor = backgroundColor,
            title = PickeTopAppBarTitle.Center(stringResource(Res.string.shared_philosopher_type_title)),
            onBackClick = { onAction(SharedPhilosopherTypeUiAction.BackClick) },
            titleColor = PickeTheme.colors.textSubtler
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SpacingTokens.s16, vertical = SpacingTokens.s20),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.s32)
        ) {
            when {
                uiState.isLoading -> PhilosopherTypeSkeleton()

                philosopherType != null -> {
                    SharedPhilosopherTypeHeaderSection(philosopher = philosopherType.myPhilosopher)

                    SharedPhilosopherTypeTraitSection(traits = philosopherType.traits)

                    SharedPhilosopherTypePreferenceReportSection(preferenceReport = philosopherType.preferenceReport)

                    SharedPhilosopherTypeMatchSection(
                        bestMatch = philosopherType.bestMatch,
                        worstMatch = philosopherType.worstMatch
                    )

                    PickeButton(
                        text = stringResource(Res.string.shared_philosopher_type_my_button),
                        onClick = { onAction(SharedPhilosopherTypeUiAction.MyPhilosopherTypeClick) }
                    )
                }

                else -> PickeLoadFailedSection(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun SharedPhilosopherTypeHeaderSection(
    philosopher: PhilosopherCardUiModel,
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
                .height(SharedPhilosopherTypeScreenDimens.headerTopLineHeight)
                .background(PickeTheme.colors.borderPrimaryDefault)
        )

        PhilosopherTypeProfile(
            label = stringResource(Res.string.shared_philosopher_type_title),
            philosopher = philosopher,
            modifier = Modifier
                .padding(horizontal = SpacingTokens.s24, vertical = SpacingTokens.s16)
                .padding(vertical = SpacingTokens.s20)
        )
    }
}

@Composable
private fun SharedPhilosopherTypeTraitSection(
    traits: List<PhilosopherTraitUiModel>,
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
private fun SharedPhilosopherTypePreferenceReportSection(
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
private fun SharedPhilosopherTypeMatchSection(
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
private fun SharedPhilosopherTypeContentPreview() {
    PickeTheme {
        SharedPhilosopherTypeContent(
            uiState = SharedPhilosopherTypeUiState(
                isLoading = false,
                philosopherType = DummyData.dummyPhilosopherType
            ),
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중", showBackground = true)
@Composable
private fun SharedPhilosopherTypeContentLoadingPreview() {
    PickeTheme {
        SharedPhilosopherTypeContent(
            uiState = SharedPhilosopherTypeUiState(),
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패", showBackground = true)
@Composable
private fun SharedPhilosopherTypeContentLoadFailedPreview() {
    PickeTheme {
        SharedPhilosopherTypeContent(
            uiState = SharedPhilosopherTypeUiState(isLoading = false),
            onAction = {}
        )
    }
}