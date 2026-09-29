package com.nao.foodlog.ui.home

data class FoodLogUiModel(
    val id: Long,
    val storeName: String,
    val rating: Int,
    val visitedDate: String,
    val memo: String
)
