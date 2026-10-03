package com.nao.foodlog.ui.home

import com.nao.foodlog.data.local.entity.FoodLog
import com.nao.foodlog.ui.util.formatDate

fun FoodLog.toUiModel(): FoodLogUiModel =
    FoodLogUiModel(
        id = id,
        storeName = storeName,
        visitedDate = formatDate(visitDate),
        rating = rating,
        memo = memo
    )
