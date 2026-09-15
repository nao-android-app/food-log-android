package com.nao.foodlog.ui.home

data class HomeUiState(
    val query: String = "",
    val foodLogs: List<FoodLogUiModel> = emptyList(),
    val totalCount: Int = 0,
    val resultCount: Int = 0
) {
    val isEmptyState: Boolean
        get() = query.isBlank() && foodLogs.isEmpty()
}
