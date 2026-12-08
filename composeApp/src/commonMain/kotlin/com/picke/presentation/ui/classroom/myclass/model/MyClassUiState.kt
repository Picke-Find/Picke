package com.picke.presentation.ui.classroom.myclass.model

data class MyClassUiState(
    val isLoading: Boolean = true,
    val selectedFilter: MyClassFilter = MyClassFilter.ALL,
    val classes: List<MyClassUiModel>? = null
) {
    val filteredClasses: List<MyClassUiModel>?
        get() = when (selectedFilter) {
            MyClassFilter.ALL -> classes
            MyClassFilter.IN_PROGRESS -> classes?.filter { it.isInProgress }
            MyClassFilter.ENDED -> classes?.filterNot { it.isInProgress }
        }
}