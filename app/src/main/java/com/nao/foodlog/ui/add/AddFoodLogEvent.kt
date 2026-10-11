package com.nao.foodlog.ui.add

sealed interface AddFoodLogEvent {
    data object Saved : AddFoodLogEvent
    data object SaveFailed : AddFoodLogEvent
}
