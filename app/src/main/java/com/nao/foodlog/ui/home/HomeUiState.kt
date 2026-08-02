package com.nao.foodlog.ui.home

data class HomeUiState(
    val foodLogs: List<FoodLogUiModel> = emptyList()
)
