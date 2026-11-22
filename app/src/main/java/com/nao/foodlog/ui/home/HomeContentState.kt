package com.nao.foodlog.ui.home

import com.nao.foodlog.ui.model.FoodLogUiModel

sealed interface HomeContentState {
    data object Loading : HomeContentState
    data object Empty : HomeContentState
    data object NoResult : HomeContentState
    data class Content(
        val foodLogs: List<FoodLogUiModel>
    ) : HomeContentState
}
