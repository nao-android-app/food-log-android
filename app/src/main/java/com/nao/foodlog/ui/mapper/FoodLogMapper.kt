package com.nao.foodlog.ui.mapper

import com.nao.foodlog.data.local.entity.FoodLog
import com.nao.foodlog.ui.model.CategoryType
import com.nao.foodlog.ui.model.FoodLogUiModel
import com.nao.foodlog.ui.util.formatDate

fun FoodLog.toUiModel(): FoodLogUiModel =
    FoodLogUiModel(
        id = id,
        storeName = storeName,
        category = CategoryType.fromName(category),
        visitedDate = formatDate(visitDate),
        rating = rating,
        memo = memo
    )
