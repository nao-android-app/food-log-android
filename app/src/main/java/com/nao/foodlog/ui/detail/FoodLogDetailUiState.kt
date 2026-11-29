package com.nao.foodlog.ui.detail

import com.nao.foodlog.ui.model.FoodLogUiModel

data class FoodLogDetailUiState(
    val foodLog: FoodLogUiModel? = null,
    val isDeleting: Boolean = false
)
