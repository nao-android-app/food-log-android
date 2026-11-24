package com.nao.foodlog.testutil

import com.nao.foodlog.ui.model.CategoryType
import com.nao.foodlog.ui.model.FoodLogUiModel

fun createFoodLogUiModel(
    id: Long = 1L,
    storeName: String = "カフェ青空",
    category: CategoryType? = CategoryType.CAFE,
    rating: Int = 4,
    visitedDate: String = "2026/12/31",
    memo: String = "テラス席からの眺めが良かった"
) = FoodLogUiModel(
    id = id,
    storeName = storeName,
    category = category,
    rating = rating,
    visitedDate = visitedDate,
    memo = memo
)
