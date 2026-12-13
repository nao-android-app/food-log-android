package com.nao.foodlog.testutil

import com.nao.foodlog.data.local.entity.FoodLog

fun createFoodLog(
    id: Long = 0L,
    storeName: String = "カフェ青空",
    normalizedStoreName: String = storeName,
    category: String? = "CAFE",
    visitDate: Long = 1L,
    rating: Int = 4,
    memo: String = "テラス席からの眺めが良かった"
) = FoodLog(
    id = id,
    storeName = storeName,
    normalizedStoreName = normalizedStoreName,
    category = category,
    visitDate = visitDate,
    rating = rating,
    memo = memo
)
