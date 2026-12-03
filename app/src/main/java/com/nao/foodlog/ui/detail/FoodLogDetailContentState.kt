package com.nao.foodlog.ui.detail

import com.nao.foodlog.ui.model.FoodLogUiModel

sealed interface FoodLogDetailContentState {
    data object Loading : FoodLogDetailContentState
    data object NotFound : FoodLogDetailContentState
    data object Error : FoodLogDetailContentState
    data class Content(
        val foodLog: FoodLogUiModel,
        val isDeleting: Boolean = false
    ) : FoodLogDetailContentState
}
