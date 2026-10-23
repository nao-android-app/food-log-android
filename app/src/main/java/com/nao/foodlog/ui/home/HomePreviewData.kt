package com.nao.foodlog.ui.home

import com.nao.foodlog.ui.model.CategoryType

internal val previewFoodLogs = listOf(
    FoodLogUiModel(
        id = 1,
        storeName = "中華麺工房 麺乃国 新宿店",
        category = CategoryType.RESTAURANT,
        visitedDate = "2026/09/01",
        rating = 4,
        memo = "30分ほど並んだ。開店前が狙い目。"
    ),
    FoodLogUiModel(
        id = 2,
        storeName = "喫茶マリー",
        category = CategoryType.CAFE,
        visitedDate = "2026/06/07",
        rating = 5,
        memo = "浅煎りのハンドドリップがすごくフルーティーで好み。ショートケーキが" +
                "売り切れだったため、次回は注文したい。"
    ),
    FoodLogUiModel(
        id = 3,
        storeName = "BAKERY GREEN",
        category = CategoryType.OTHER,
        visitedDate = "2026/06/10",
        rating = 3,
        memo = ""
    ),
    FoodLogUiModel(
        id = 4,
        storeName = "おだしとごはん 紬",
        visitedDate = "2026/10/01",
        rating = 3,
        memo = "出汁茶漬けがおいしい"
    ),
    FoodLogUiModel(
        id = 6,
        storeName = "メゾン・ド・パティスリー・エ・カフェ・ルミエール・ド・ラヴニール",
        visitedDate = "2026/08/10",
        rating = 3,
        memo = ""
    ),
    FoodLogUiModel(
        id = 7,
        storeName = "日本料理 辻村",
        visitedDate = "2026/08/22",
        rating = 5,
        memo = ""
    )
)
