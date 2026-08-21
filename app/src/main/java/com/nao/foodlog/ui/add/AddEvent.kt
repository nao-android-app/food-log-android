package com.nao.foodlog.ui.add

sealed interface AddEvent {
    data object Saved : AddEvent
    data object SaveFailed : AddEvent
}
