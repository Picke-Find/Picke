package com.picke.presentation.ui.classroom.classcreate

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.ui.classroom.classcreate.component.ClassMethodGuideSheet
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateMethod
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateUiAction
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateUiEvent
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateUiState
import com.picke.presentation.ui.classroom.classcreate.step.ClassCreateMethodStep
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.component.PickeHeadline
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.PickeTopAppBarTitle
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.class_create_method_description
import com.picke.resources.class_create_method_headline
import com.picke.resources.class_create_set_topic
import com.picke.resources.class_create_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ClassCreateScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ClassCreateViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                ClassCreateUiEvent.NavigateBack -> onNavigateBack()
            }
        }
    }

    ClassCreateContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun ClassCreateContent(
    uiState: ClassCreateUiState,
    onAction: (ClassCreateUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = PickeTheme.colors.backgroundBeige

    Scaffold(
        modifier = modifier
            .background(backgroundColor)
            .systemBarsPadding(),
        topBar = {
            PickeTopAppBar(
                backgroundColor = backgroundColor,
                title = PickeTopAppBarTitle.Center(stringResource(Res.string.class_create_title)),
                onBackClick = { onAction(ClassCreateUiAction.BackClick) },
                titleColor = PickeTheme.colors.textSubtler
            )
        },
        bottomBar = {
            PickeButton(
                text = stringResource(Res.string.class_create_set_topic),
                onClick = {},
                modifier = Modifier.padding(
                    start = SpacingTokens.s16,
                    end = SpacingTokens.s16,
                    bottom = SpacingTokens.s16
                )
            )
        },
        containerColor = backgroundColor,
        contentWindowInsets = WindowInsets(0.dp)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(SpacingTokens.s16)
        ) {
            PickeHeadline(
                title = stringResource(Res.string.class_create_method_headline),
                description = stringResource(Res.string.class_create_method_description)
            )

            Spacer(modifier = Modifier.height(SpacingTokens.s32))
            ClassCreateMethodStep(
                selectedMethod = uiState.method,
                onMethodSelect = { method -> onAction(ClassCreateUiAction.MethodSelect(method)) },
                onGuideClick = { method -> onAction(ClassCreateUiAction.GuideClick(method)) }
            )
        }
    }

    uiState.guideMethod?.let { method ->
        ClassMethodGuideSheet(
            method = method,
            onDismiss = { onAction(ClassCreateUiAction.GuideSheetDismiss) }
        )
    }
}

@Preview(name = "방식 선택", showBackground = true)
@Composable
private fun ClassCreateContentPreview() {
    PickeTheme {
        ClassCreateContent(
            uiState = ClassCreateUiState(),
            onAction = {}
        )
    }
}

@Preview(name = "이용 가이드", showBackground = true)
@Composable
private fun ClassCreateContentGuidePreview() {
    PickeTheme {
        ClassCreateContent(
            uiState = ClassCreateUiState(guideMethod = ClassCreateMethod.AI_TOPIC),
            onAction = {}
        )
    }
}