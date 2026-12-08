package com.picke.presentation.ui.todaybattle

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.picke.presentation.share.ContentSharer
import com.picke.presentation.share.rememberContentSharer
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.component.PickeEmptyState
import com.picke.presentation.ui.component.PickeLoadFailedSection
import com.picke.presentation.ui.component.PickeTagChip
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarAction
import com.picke.presentation.ui.component.PickeVersusBadge
import com.picke.presentation.ui.component.PickeVersusBadgeSize
import com.picke.presentation.ui.component.dialog.ShareDialog
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.ui.todaybattle.component.TodayBattleDurationChip
import com.picke.presentation.ui.todaybattle.component.TodayBattleOptionCard
import com.picke.presentation.ui.todaybattle.component.TodayBattleSkeleton
import com.picke.presentation.ui.todaybattle.model.TodayBattleOptionUiModel
import com.picke.presentation.ui.todaybattle.model.TodayBattleUiAction
import com.picke.presentation.ui.todaybattle.model.TodayBattleUiEvent
import com.picke.presentation.ui.todaybattle.model.TodayBattleUiModel
import com.picke.presentation.ui.todaybattle.model.TodayBattleUiState
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.ic_share
import com.picke.resources.share_link_copied
import com.picke.resources.toast_action_failed
import com.picke.resources.toast_load_failed
import com.picke.resources.today_battle_empty
import com.picke.resources.today_battle_enter
import com.picke.resources.top_app_bar_share
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private const val IMAGE_DIM_ALPHA = 0.2f
private const val GRADIENT_SOLID_STOP = 0.445f
private const val TODAY_BATTLE_OPTION_COUNT = 2

private object TodayBattleScreenDimens {
    val imageHeight = 512.dp
}

@Composable
fun TodayBattleScreen(
    onNavigateBack: () -> Unit,
    onNavigateToScenario: (Long) -> Unit,
    onNavigateToBattle: (Long) -> Unit,
    modifier: Modifier = Modifier,
    contentSharer: ContentSharer = rememberContentSharer(),
    viewModel: TodayBattleViewModel = koinViewModel(parameters = { parametersOf(contentSharer) })
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                TodayBattleUiEvent.NavigateBack -> onNavigateBack()

                is TodayBattleUiEvent.NavigateToScenario -> onNavigateToScenario(event.battleId)

                is TodayBattleUiEvent.NavigateToBattle -> onNavigateToBattle(event.battleId)

                TodayBattleUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))

                TodayBattleUiEvent.ShowActionFailedToast -> toastState.show(getString(Res.string.toast_action_failed))

                TodayBattleUiEvent.ShowLinkCopiedToast -> toastState.show(getString(Res.string.share_link_copied))
            }
        }
    }

    TodayBattleContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun TodayBattleContent(
    uiState: TodayBattleUiState,
    onAction: (TodayBattleUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val captureLayer = rememberGraphicsLayer()

    val todayBattles = uiState.todayBattles
    val todayBattle = todayBattles?.firstOrNull()

    LaunchedEffect(uiState.isInstagramCaptureRequested) {
        if (uiState.isInstagramCaptureRequested) {
            onAction(TodayBattleUiAction.InstagramCaptureReceive(captureLayer.toImageBitmap()))
        }
    }

    if (uiState.isLoading || todayBattle != null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(PickeTheme.colors.gray800)
        ) {
            if (todayBattle != null) {
                TodayBattleBody(
                    todayBattle = todayBattle,
                    captureLayer = captureLayer,
                    selectedOptionId = uiState.selectedOptionId,
                    isEnterEnabled = uiState.isEnterEnabled,
                    onOptionSelect = { optionId ->
                        onAction(TodayBattleUiAction.OptionSelect(optionId))
                    },
                    onEnterClick = { onAction(TodayBattleUiAction.EnterClick) },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                TodayBattleSkeleton()
            }

            PickeTopAppBar(
                backgroundColor = Color.Transparent,
                modifier = Modifier.statusBarsPadding(),
                onBackClick = { onAction(TodayBattleUiAction.BackClick) },
                backIconColor = PickeTheme.colors.colorIconInverse,
                actions = {
                    if (todayBattle != null) {
                        PickeTopAppBarAction(
                            icon = Res.drawable.ic_share,
                            contentDescription = stringResource(Res.string.top_app_bar_share),
                            onClick = { onAction(TodayBattleUiAction.ShareClick) },
                            tint = PickeTheme.colors.colorIconInverse
                        )
                    }
                }
            )
        }
    } else {
        TodayBattleUnavailableSection(
            isLoadFailed = todayBattles == null,
            onBackClick = { onAction(TodayBattleUiAction.BackClick) },
            modifier = modifier
        )
    }

    if (uiState.share.isDialogVisible) {
        ShareDialog(
            channels = uiState.share.channels,
            onChannelClick = { channel -> onAction(TodayBattleUiAction.ShareChannelClick(channel)) },
            onDismiss = { onAction(TodayBattleUiAction.ShareDismiss) }
        )
    }
}

@Composable
private fun TodayBattleUnavailableSection(
    isLoadFailed: Boolean,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.gray800

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .statusBarsPadding()
    ) {
        PickeTopAppBar(
            backgroundColor = backgroundColor,
            onBackClick = onBackClick,
            backIconColor = PickeTheme.colors.colorIconInverse
        )

        if (isLoadFailed) {
            PickeLoadFailedSection(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(SpacingTokens.s16)
            )
        } else {
            PickeEmptyState(
                message = stringResource(Res.string.today_battle_empty),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        }
    }
}

@Composable
private fun TodayBattleBody(
    todayBattle: TodayBattleUiModel,
    captureLayer: GraphicsLayer,
    selectedOptionId: Long?,
    isEnterEnabled: Boolean,
    onOptionSelect: (Long) -> Unit,
    onEnterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = PickeTheme.colors.gray800
    val imageDimColor = PickeTheme.colors.gray900.copy(alpha = IMAGE_DIM_ALPHA)

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(containerColor)
                .drawWithContent {
                    captureLayer.record { this@drawWithContent.drawContent() }
                    drawLayer(captureLayer)
                }
        ) {
            AsyncImage(
                model = todayBattle.thumbnailUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TodayBattleScreenDimens.imageHeight)
                    .drawWithContent {
                        drawContent()
                        drawRect(color = imageDimColor)
                    },
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawRect(
                            brush = Brush.verticalGradient(
                                0f to Color.Transparent,
                                GRADIENT_SOLID_STOP to containerColor
                            )
                        )
                    }
                    .padding(
                        start = SpacingTokens.s16,
                        end = SpacingTokens.s16,
                        bottom = SpacingTokens.s32
                    ),
                verticalArrangement = Arrangement.spacedBy(
                    space = SpacingTokens.s32,
                    alignment = Alignment.Bottom
                )
            ) {
                TodayBattleInfoSection(
                    todayBattle = todayBattle,
                    modifier = Modifier.fillMaxWidth()
                )

                TodayBattleOptionSection(
                    options = todayBattle.options,
                    selectedOptionId = selectedOptionId,
                    onOptionSelect = onOptionSelect
                )
            }
        }

        TodayBattleBottomSection(
            isEnterEnabled = isEnterEnabled,
            onEnterClick = onEnterClick
        )
    }
}

@Composable
private fun TodayBattleInfoSection(
    todayBattle: TodayBattleUiModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)) {
            todayBattle.tags.forEach { tag ->
                PickeTagChip(name = tag)
            }
        }

        Spacer(modifier = Modifier.height(SpacingTokens.s20))
        Text(
            text = todayBattle.title,
            color = PickeTheme.colors.colorTextInverse,
            textAlign = TextAlign.Center,
            style = PickeTheme.typography.headingXlBold
        )

        Spacer(modifier = Modifier.height(SpacingTokens.s12))
        Text(
            text = todayBattle.summary,
            color = PickeTheme.colors.colorTextMuted,
            textAlign = TextAlign.Center,
            style = PickeTheme.typography.bodySmRegular
        )

        Spacer(modifier = Modifier.height(SpacingTokens.s16))
        TodayBattleDurationChip(audioDuration = todayBattle.audioDuration)
    }
}

@Composable
private fun TodayBattleOptionSection(
    options: List<TodayBattleOptionUiModel>,
    selectedOptionId: Long?,
    onOptionSelect: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12)) {
            options.take(TODAY_BATTLE_OPTION_COUNT).forEach { option ->
                TodayBattleOptionCard(
                    option = option,
                    isSelected = selectedOptionId == option.optionId,
                    onClick = { onOptionSelect(option.optionId) }
                )
            }
        }

        PickeVersusBadge(size = PickeVersusBadgeSize.LARGE)
    }
}

@Composable
private fun TodayBattleBottomSection(
    isEnterEnabled: Boolean,
    onEnterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .navigationBarsPadding()
            .padding(start = SpacingTokens.s16, end = SpacingTokens.s16, bottom = SpacingTokens.s40)
    ) {
        PickeButton(
            text = stringResource(Res.string.today_battle_enter),
            onClick = onEnterClick,
            enabled = isEnterEnabled,
            disabledBackgroundColor = PickeTheme.colors.primary300
        )
    }
}

@Preview(name = "오늘의 배틀", showBackground = true)
@Composable
private fun TodayBattleContentPreview() {
    PickeTheme {
        TodayBattleContent(
            uiState = TodayBattleUiState(
                isLoading = false,
                todayBattles = listOf(DummyData.dummyTodayBattle),
                selectedOptionId = DummyData.dummyTodayBattle.options.first().optionId
            ),
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중", showBackground = true)
@Composable
private fun TodayBattleContentLoadingPreview() {
    PickeTheme {
        TodayBattleContent(
            uiState = TodayBattleUiState(),
            onAction = {}
        )
    }
}

@Preview(name = "선정된 배틀 없음", showBackground = true)
@Composable
private fun TodayBattleContentEmptyPreview() {
    PickeTheme {
        TodayBattleContent(
            uiState = TodayBattleUiState(isLoading = false, todayBattles = emptyList()),
            onAction = {}
        )
    }
}

@Preview(name = "불러오기 실패", showBackground = true)
@Composable
private fun TodayBattleContentLoadFailedPreview() {
    PickeTheme {
        TodayBattleContent(
            uiState = TodayBattleUiState(isLoading = false),
            onAction = {}
        )
    }
}