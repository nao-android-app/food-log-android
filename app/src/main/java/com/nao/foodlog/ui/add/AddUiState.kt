package com.nao.foodlog.ui.add

data class AddUiState(
    val storeName: String = "",
    val selectedDate: Long? = null,
    val rating: Int = 0,
    val memo: String = ""
)
