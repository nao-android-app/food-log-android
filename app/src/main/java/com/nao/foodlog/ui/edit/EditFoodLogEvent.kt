package com.nao.foodlog.ui.edit

sealed interface EditFoodLogEvent {
    data object Updated : EditFoodLogEvent
    data object UpdateFailed : EditFoodLogEvent
}
