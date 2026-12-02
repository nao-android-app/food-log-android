package com.nao.foodlog.ui.detail

data class FoodLogDetailUiState(
    val contentState: FoodLogDetailContentState = FoodLogDetailContentState.Loading,
    val isDeleting: Boolean = false
)
