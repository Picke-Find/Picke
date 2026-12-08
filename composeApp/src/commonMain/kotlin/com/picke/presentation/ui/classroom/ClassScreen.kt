package com.picke.presentation.ui.classroom

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picke.presentation.ui.classroom.component.ClassShortcutCard
import com.picke.presentation.ui.classroom.model.ClassTicketDialog
import com.picke.presentation.ui.classroom.model.ClassUiAction
import com.picke.presentation.ui.classroom.model.ClassUiEvent
import com.picke.presentation.ui.classroom.model.ClassUiState
import com.picke.presentation.ui.component.LocalPickeToastState
import com.picke.presentation.ui.component.PickeButton
import com.picke.presentation.ui.component.PickeTopAppBar
import com.picke.presentation.ui.component.dialog.PickeConfirmDialog
import com.picke.presentation.ui.component.dialog.PickeConfirmDialogStyle
import com.picke.presentation.ui.theme.PickeTheme
import com.picke.presentation.ui.theme.tokens.SpacingTokens
import com.picke.resources.Res
import com.picke.resources.class_create_dialog_expired
import com.picke.resources.class_create_dialog_no_ticket
import com.picke.resources.class_create_title
import com.picke.resources.class_intro_description
import com.picke.resources.class_intro_title
import com.picke.resources.class_join_action
import com.picke.resources.class_join_code_description
import com.picke.resources.class_my_class_description
import com.picke.resources.class_ticket_register
import com.picke.resources.dialog_dismiss
import com.picke.resources.img_class_background
import com.picke.resources.img_class_join_code
import com.picke.resources.img_class_my_desk
import com.picke.resources.my_class_title
import com.picke.resources.ticket_register_dialog_register
import com.picke.resources.toast_load_failed
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private object ClassScreenDimens {
    val joinCardImageSize = 169.dp
    val joinCardImageEndOverflow = 70.dp
    val joinCardImageBottomOverflow = 55.dp
    val myClassCardImageSize = 130.dp
    val myClassCardImageEndOverflow = 7.dp
    val myClassCardImageBottomOverflow = 50.dp
    val ticketVerticalPadding = 10.dp
}

@Composable
fun ClassScreen(
    onNavigateBack: () -> Unit,
    onNavigateToTicket: () -> Unit,
    onNavigateToTicketRegister: () -> Unit,
    onNavigateToClassJoin: () -> Unit,
    onNavigateToMyClass: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ClassViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val toastState = LocalPickeToastState.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                ClassUiEvent.NavigateBack -> onNavigateBack()

                ClassUiEvent.NavigateToClassJoin -> onNavigateToClassJoin()

                ClassUiEvent.NavigateToMyClass -> onNavigateToMyClass()

                ClassUiEvent.NavigateToTicket -> onNavigateToTicket()

                ClassUiEvent.NavigateToTicketRegister -> onNavigateToTicketRegister()

                ClassUiEvent.ShowLoadFailedToast -> toastState.show(getString(Res.string.toast_load_failed))
            }
        }
    }

    ClassContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
private fun ClassContent(
    uiState: ClassUiState,
    onAction: (ClassUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PickeTheme.colors.backgroundBeige)
    ) {
        Image(
            painter = painterResource(Res.drawable.img_class_background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            alignment = Alignment.TopCenter,
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            PickeTopAppBar(
                backgroundColor = Color.Transparent,
                onBackClick = { onAction(ClassUiAction.BackClick) },
                backIconColor = PickeTheme.colors.colorTextInverse
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(
                        start = SpacingTokens.s16,
                        top = SpacingTokens.s24,
                        end = SpacingTokens.s16,
                        bottom = SpacingTokens.s16
                    ),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ClassIntroSection()

                ClassMenuSection(
                    onJoinClick = { onAction(ClassUiAction.JoinClick) },
                    onMyClassClick = { onAction(ClassUiAction.MyClassClick) },
                    onCreateClick = { onAction(ClassUiAction.CreateClick) },
                    onTicketClick = { onAction(ClassUiAction.TicketClick) }
                )
            }
        }
    }

    uiState.ticketDialog?.let { ticketDialog ->
        val messageRes = when (ticketDialog) {
            ClassTicketDialog.NO_TICKET -> Res.string.class_create_dialog_no_ticket
            ClassTicketDialog.EXPIRED -> Res.string.class_create_dialog_expired
        }

        PickeConfirmDialog(
            message = stringResource(messageRes),
            onConfirm = { onAction(ClassUiAction.TicketDialogDismiss) },
            onDismiss = { onAction(ClassUiAction.TicketDialogRegisterClick) },
            confirmText = stringResource(Res.string.dialog_dismiss),
            dismissText = stringResource(Res.string.ticket_register_dialog_register),
            style = PickeConfirmDialogStyle.BODY,
            onDismissRequest = { onAction(ClassUiAction.TicketDialogDismiss) }
        )
    }
}

@Composable
private fun ClassIntroSection(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s12),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(Res.string.class_intro_title),
            color = PickeTheme.colors.colorTextInverse,
            textAlign = TextAlign.Center,
            style = PickeTheme.typography.headingXlBold
        )
        Text(
            text = stringResource(Res.string.class_intro_description),
            color = PickeTheme.colors.colorTextMuted,
            textAlign = TextAlign.Center,
            style = PickeTheme.typography.bodyLgSemiBold
        )
    }
}

@Composable
private fun ClassMenuSection(
    onJoinClick: () -> Unit,
    onMyClassClick: () -> Unit,
    onCreateClick: () -> Unit,
    onTicketClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.s8)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(SpacingTokens.s6)) {
            ClassShortcutCard(
                title = stringResource(Res.string.class_join_action),
                description = stringResource(Res.string.class_join_code_description),
                image = Res.drawable.img_class_join_code,
                imageSize = ClassScreenDimens.joinCardImageSize,
                imageEndOverflow = ClassScreenDimens.joinCardImageEndOverflow,
                imageBottomOverflow = ClassScreenDimens.joinCardImageBottomOverflow,
                onClick = onJoinClick,
                modifier = Modifier.weight(1f)
            )
            ClassShortcutCard(
                title = stringResource(Res.string.my_class_title),
                description = stringResource(Res.string.class_my_class_description),
                image = Res.drawable.img_class_my_desk,
                imageSize = ClassScreenDimens.myClassCardImageSize,
                imageEndOverflow = ClassScreenDimens.myClassCardImageEndOverflow,
                imageBottomOverflow = ClassScreenDimens.myClassCardImageBottomOverflow,
                onClick = onMyClassClick,
                modifier = Modifier.weight(1f)
            )
        }

        Column {
            PickeButton(
                text = stringResource(Res.string.class_create_title),
                onClick = onCreateClick
            )

            Text(
                text = stringResource(Res.string.class_ticket_register),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(interactionSource = null, indication = null, onClick = onTicketClick)
                    .padding(vertical = ClassScreenDimens.ticketVerticalPadding),
                color = PickeTheme.colors.colorTextMuted,
                textAlign = TextAlign.Center,
                style = PickeTheme.typography.captionLgMedium
            )
        }
    }
}

@Preview(name = "기본", showBackground = true)
@Composable
private fun ClassContentPreview() {
    PickeTheme {
        ClassContent(
            uiState = ClassUiState(),
            onAction = {}
        )
    }
}

@Preview(name = "이용권 없음", showBackground = true)
@Composable
private fun ClassContentNoTicketPreview() {
    PickeTheme {
        ClassContent(
            uiState = ClassUiState(ticketDialog = ClassTicketDialog.NO_TICKET),
            onAction = {}
        )
    }
}

@Preview(name = "이용권 종료", showBackground = true)
@Composable
private fun ClassContentExpiredPreview() {
    PickeTheme {
        ClassContent(
            uiState = ClassUiState(ticketDialog = ClassTicketDialog.EXPIRED),
            onAction = {}
        )
    }
}