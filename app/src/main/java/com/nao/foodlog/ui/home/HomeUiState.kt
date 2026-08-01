package com.nao.foodlog.ui.home

import com.nao.foodlog.data.local.entity.FoodLog

data class HomeUiState(
    val foodLogs: List<FoodLog> = emptyList()
)
