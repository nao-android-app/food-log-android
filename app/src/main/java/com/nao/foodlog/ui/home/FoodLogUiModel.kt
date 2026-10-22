package com.nao.foodlog.ui.home

import com.nao.foodlog.ui.model.CategoryType

data class FoodLogUiModel(
    val id: Long,
    val storeName: String,
    val category: CategoryType? = null,
    val rating: Int,
    val visitedDate: String,
    val memo: String
)
