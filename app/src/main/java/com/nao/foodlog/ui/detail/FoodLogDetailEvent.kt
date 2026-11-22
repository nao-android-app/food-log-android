package com.nao.foodlog.ui.detail

sealed interface FoodLogDetailEvent {
    data object Deleted : FoodLogDetailEvent
    data object DeleteFailed : FoodLogDetailEvent
}
