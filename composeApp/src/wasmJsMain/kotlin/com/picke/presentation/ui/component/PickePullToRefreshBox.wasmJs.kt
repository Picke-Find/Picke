package com.picke.presentation.ui.component

internal actual fun isPullToRefreshSupported(): Boolean = isCoarsePointer()

private fun isCoarsePointer(): Boolean = js("window.matchMedia('(pointer: coarse)').matches")