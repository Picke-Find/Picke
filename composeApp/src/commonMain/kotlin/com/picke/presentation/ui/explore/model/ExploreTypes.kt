package com.picke.presentation.ui.explore.model

enum class ExploreCategory(val apiValue: String?) {
    ALL(null),
    PHILOSOPHY("철학"),
    LITERATURE("문학"),
    ART("예술"),
    SCIENCE("과학"),
    SOCIETY("사회"),
    HISTORY("역사")
}

enum class ExploreSort(val apiValue: String) {
    POPULAR("POPULAR"),
    LATEST("LATEST")
}