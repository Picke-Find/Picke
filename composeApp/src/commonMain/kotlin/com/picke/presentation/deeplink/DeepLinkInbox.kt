package com.picke.presentation.deeplink

import com.picke.presentation.navigation.AppRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object DeepLinkInbox {

    private val _route = MutableStateFlow<AppRoute?>(null)
    val route: StateFlow<AppRoute?> = _route.asStateFlow()

    fun receive(url: String) {
        val route = deepLinkRoute(url) ?: return
        receive(route)
    }

    fun receive(route: AppRoute) {
        _route.value = route
    }

    fun consume(route: AppRoute) {
        _route.compareAndSet(route, null)
    }
}