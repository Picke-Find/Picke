package com.picke.presentation.model

internal sealed interface AppMutation {

    data object NotificationPermissionNotAsked : AppMutation
}