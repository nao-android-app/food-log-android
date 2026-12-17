package com.nao.foodlog.ui.mapper

import com.nao.foodlog.data.local.entity.FoodLog
import com.nao.foodlog.ui.edit.EditFoodLogContentState
import com.nao.foodlog.ui.model.CategoryType

fun FoodLog.toEditContentState(): EditFoodLogContentState.Content =
    EditFoodLogContentState.Content(
        storeName = storeName,
        selectedCategory = CategoryType.fromName(category),
        selectedDate = visitDate,
        rating = rating,
        memo = memo
    )
