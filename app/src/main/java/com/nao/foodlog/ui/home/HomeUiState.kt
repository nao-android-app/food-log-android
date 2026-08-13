package com.nao.foodlog.ui.home

data class HomeUiState(
    val query: String = "",
    val foodLogs: List<FoodLogUiModel> = emptyList()
) {
    val isEmptyState: Boolean
        get() = query.isBlank() && foodLogs.isEmpty()
}
