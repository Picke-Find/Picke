package com.picke.presentation.ui.vote

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.SubcomposeAsyncImage
import com.picke.presentation.share.ContentSharer
import com.picke.presentation.share.rememberContentSharer
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.component.PickeEmptyState
import com.picke.presentation.ui.component.PickeTagChip
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarAction
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.component.PickeVersusBadge
import com.picke.presentation.ui.component.dialog.PickeSingleActionDialog
import com.picke.presentation.ui.component.dialog.ShareDialog
import com.picke.presentation.ui.component.shimmer
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.presentation.ui.vote.component.VoteDeadlineRow
import com.picke.presentation.ui.vote.component.VoteOptionCard
import com.picke.presentation.ui.vote.component.VoteSkeleton
import com.picke.presentation.ui.vote.model.BattleDetailUiModel
import com.picke.presentation.ui.vote.model.BattleOptionUiModel
import com.picke.presentation.ui.vote.model.VoteClassInfoUiModel
import com.picke.presentation.ui.vote.model.VoteScreenStyle
import com.picke.presentation.ui.vote.model.VoteType
import com.picke.presentation.ui.vote.model.VoteUiAction
import com.picke.presentation.ui.vote.model.VoteUiEvent
import com.picke.presentation.ui.vote.model.VoteUiState
import com.picke.presentation.ui.vote.model.voteScreenStyle
import com.picke.presentation.util.DummyData
import com.picke.resources.Res
import com.picke.resources.ic_share
import com.picke.resources.share_link_copied
import com.picke.resources.toast_action_failed
import com.picke.resources.toast_load_failed
import com.picke.resources.top_app_bar_share
import com.picke.resources.vote_battle_not_found
import com.picke.resources.vote_point_shortage_button
import com.picke.resources.vote_point_shortage_message
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private const val IMAGE_TOP_DIM_ALPHA = 0.3f
private const val VOTE_OPTION_COUNT = 2

@Composable
fun VoteScreen(
    voteType: VoteType,
    onNavigateBack: () -> Unit,
    onNavigateToNextStep: (Long) -> Unit,
    modifier: Modifier = Modifier,
    contentSharer: ContentSharer = rememberContentSharer(),
    viewModel: VoteViewModel = koinViewModel(parameters = { parametersOf(voteType, contentSharer) })
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                VoteUiEvent.NavigateBack -> onNavigateBack()

                is VoteUiEvent.NavigateToNextStep -> onNavigateToNextStep(event.battleId)

                VoteUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))

                VoteUiEvent.ShowActionFailedToast -> toastState.show(getString(Res.string.toast_action_failed))

                VoteUiEvent.ShowLinkCopiedToast -> toastState.show(getString(Res.string.share_link_copied))
            }
        }
    }

    VoteContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
fun VoteContent(
    uiState: VoteUiState,
    onAction: (VoteUiAction) -> Unit,
    modifier: Modifier = Modifier,
    classInfo: VoteClassInfoUiModel? = null
) {
    val captureLayer = rememberGraphicsLayer()

    val style = voteScreenStyle(uiState.voteType, classInfo)
    val battleDetail = uiState.battleDetail
    val isSubmitEnabled = !style.isOptionVisible || uiState.isSubmitEnabled

    LaunchedEffect(uiState.isInstagramCaptureRequested) {
        if (uiState.isInstagramCaptureRequested) {
            onAction(VoteUiAction.InstagramCaptureReceive(captureLayer.toImageBitmap()))
        }
    }

    if (uiState.isLoading || battleDetail != null) {
        val backIconColor =
            if (battleDetail != null) PickeTheme.colors.colorIconInverse else style.loadingBackIconColor

        Box(modifier = modifier.fillMaxSize()) {
            if (battleDetail != null) {
                VoteBodySection(
                    battleDetail = battleDetail,
                    style = style,
                    captureLayer = captureLayer,
                    selectedOptionId = uiState.selectedOptionId,
                    isSubmitEnabled = isSubmitEnabled,
                    onOptionSelect = { optionId -> onAction(VoteUiAction.OptionSelect(optionId)) },
                    onSubmitClick = { onAction(VoteUiAction.SubmitClick) },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                VoteSkeleton(
                    voteType = uiState.voteType,
                    modifier = Modifier.fillMaxSize()
                )
            }

            PickeTopAppBar(
                backgroundColor = Color.Transparent,
                modifier = Modifier.statusBarsPadding(),
                title = style.topBarTitle?.let { PickeTopAppBarTitle.Center(it) },
                onBackClick = { onAction(VoteUiAction.BackClick) },
                backIconColor = backIconColor,
                titleColor = PickeTheme.colors.colorTextInverse,
                actions = {
                    if (battleDetail != null && style.isShareVisible) {
                        PickeTopAppBarAction(
                            icon = Res.drawable.ic_share,
                            contentDescription = stringResource(Res.string.top_app_bar_share),
                            onClick = { onAction(VoteUiAction.ShareClick) },
                            tint = PickeTheme.colors.colorIconInverse
                        )
                    }
                }
            )
        }
    } else {
        VoteNotFoundSection(
            onBackClick = { onAction(VoteUiAction.BackClick) },
            modifier = modifier
        )
    }

    if (uiState.share.isDialogVisible) {
        ShareDialog(
            channels = uiState.share.channels,
            onChannelClick = { channel -> onAction(VoteUiAction.ShareChannelClick(channel)) },
            onDismiss = { onAction(VoteUiAction.ShareDismiss) }
        )
    }

    if (uiState.isPointShortageDialogVisible) {
        PickeSingleActionDialog(
            message = stringResource(Res.string.vote_point_shortage_message),
            buttonText = stringResource(Res.string.vote_point_shortage_button),
            onConfirm = { onAction(VoteUiAction.PointShortageConfirm) },
            onDismiss = { onAction(VoteUiAction.PointShortageDismiss) }
        )
    }
}

@Composable
private fun VoteNotFoundSection(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .statusBarsPadding()
    ) {
        PickeTopAppBar(
            backgroundColor = backgroundColor,
            onBackClick = onBackClick
        )
        PickeEmptyState(
            message = stringResource(Res.string.vote_battle_not_found),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }
}

@Composable
private fun VoteBodySection(
    battleDetail: BattleDetailUiModel,
    style: VoteScreenStyle,
    captureLayer: GraphicsLayer,
    selectedOptionId: Long?,
    isSubmitEnabled: Boolean,
    onOptionSelect: (Long) -> Unit,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.background(style.containerColor)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .background(style.containerColor)
                .drawWithContent {
                    captureLayer.record { this@drawWithContent.drawContent() }
                    drawLayer(captureLayer)
                }
        ) {
            VoteBattleInfoSection(
                battleDetail = battleDetail,
                style = style,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            if (style.isOptionVisible) {
                Spacer(modifier = Modifier.height(SpacingTokens.s40))
                VoteOptionSection(
                    options = battleDetail.options,
                    selectedOptionId = selectedOptionId,
                    isOptionImageVisible = style.isOptionImageVisible,
                    onOptionSelect = onOptionSelect
                )
            }
        }

        Spacer(modifier = Modifier.height(SpacingTokens.s20))
        VoteBottomSection(
            submitText = stringResource(style.submitText),
            isSubmitEnabled = isSubmitEnabled,
            deadlineText = style.deadlineText,
            onSubmitClick = onSubmitClick
        )
    }
}

@Composable
private fun VoteBottomSection(
    submitText: String,
    isSubmitEnabled: Boolean,
    deadlineText: String?,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .navigationBarsPadding()
            .padding(
                start = SpacingTokens.s16,
                end = SpacingTokens.s16,
                bottom = SpacingTokens.s20
            ),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PickeButton(
            text = submitText,
            onClick = onSubmitClick,
            enabled = isSubmitEnabled,
            disabledBackgroundColor = PickeTheme.colors.primary300
        )

        if (deadlineText != null) {
            VoteDeadlineRow(deadlineText = deadlineText)
        }
    }
}

@Composable
private fun VoteBattleInfoSection(
    battleDetail: BattleDetailUiModel,
    style: VoteScreenStyle,
    modifier: Modifier = Modifier
) {
    // TODO: 토큰 동기화 - 투표 화면 검정(#000000)
    val imageTopDimColor = PickeTheme.colors.gray900.copy(alpha = IMAGE_TOP_DIM_ALPHA)

    Box(modifier = modifier) {
        SubcomposeAsyncImage(
            model = battleDetail.thumbnailUrl,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val gradient = Brush.verticalGradient(
                        colors = listOf(imageTopDimColor, Color.Transparent, style.containerColor)
                    )
                    onDrawWithContent {
                        drawContent()
                        drawRect(brush = gradient)
                    }
                },
            loading = {
                Spacer(
                    modifier = Modifier
                        .fillMaxSize()
                        .shimmer(
                            baseColor = style.shimmerBaseColor,
                            highlightColor = style.shimmerHighlightColor
                        )
                )
            },
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart)
                .padding(horizontal = SpacingTokens.s16)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)) {
                battleDetail.tags.forEach { tag ->
                    PickeTagChip(name = tag)
                }
            }

            Spacer(modifier = Modifier.height(SpacingTokens.s20))
            Text(
                text = battleDetail.title.replace(", ", ",\n"),
                color = style.titleColor,
                style = PickeTheme.typography.headingXlBold
            )

            Spacer(modifier = Modifier.height(SpacingTokens.s12))
            Text(
                text = style.fixedDescription?.let { stringResource(it) }
                    ?: battleDetail.description,
                color = style.descriptionColor,
                style = PickeTheme.typography.bodySmRegular
            )
        }
    }
}

@Composable
private fun VoteOptionSection(
    options: List<BattleOptionUiModel>,
    selectedOptionId: Long?,
    isOptionImageVisible: Boolean,
    onOptionSelect: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingTokens.s16),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
        ) {
            if (options.size >= VOTE_OPTION_COUNT) {
                options.take(VOTE_OPTION_COUNT).forEach { option ->
                    VoteOptionCard(
                        option = option,
                        isSelected = selectedOptionId == option.optionId,
                        onClick = { onOptionSelect(option.optionId) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        isImageVisible = isOptionImageVisible
                    )
                }
            }
        }

        PickeVersusBadge()
    }
}

@Preview(name = "사전 투표", showBackground = true)
@Composable
private fun VoteContentPreview() {
    PickeTheme {
        VoteContent(
            uiState = VoteUiState(
                voteType = VoteType.PRE,
                isLoading = false,
                battleDetail = DummyData.dummyBattleDetail,
                selectedOptionId = DummyData.dummyBattleDetail.options.first().optionId
            ),
            onAction = {}
        )
    }
}

@Preview(name = "최종 투표", showBackground = true)
@Composable
private fun VoteContentPostPreview() {
    PickeTheme {
        VoteContent(
            uiState = VoteUiState(
                voteType = VoteType.POST,
                isLoading = false,
                battleDetail = DummyData.dummyBattleDetail
            ),
            onAction = {}
        )
    }
}

@Preview(name = "배틀 없음", showBackground = true)
@Composable
private fun VoteContentNotFoundPreview() {
    PickeTheme {
        VoteContent(
            uiState = VoteUiState(voteType = VoteType.POST, isLoading = false),
            onAction = {}
        )
    }
}

@Preview(name = "불러오는 중", showBackground = true)
@Composable
private fun VoteContentLoadingPreview() {
    PickeTheme {
        VoteContent(
            uiState = VoteUiState(voteType = VoteType.PRE),
            onAction = {}
        )
    }
}