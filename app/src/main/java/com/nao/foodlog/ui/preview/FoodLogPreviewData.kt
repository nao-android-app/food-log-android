package com.nao.foodlog.ui.preview

import com.nao.foodlog.ui.model.CategoryType
import com.nao.foodlog.ui.model.FoodLogUiModel

internal val previewFoodLogs = listOf(
    FoodLogUiModel(
        id = 1,
        storeName = "喫茶マリー",
        category = CategoryType.CAFE,
        visitedDate = "2026/06/07",
        rating = 5,
        memo = "ショートケーキがおいしかった。"
    ),
    // 長い店舗名・メモなし
    FoodLogUiModel(
        id = 2,
        storeName = "本場イタリアの薪窯で焼き上げる本格ナポリピッツァと南イタリア郷土料理" +
                " Trattoria e Pizzeria Bella Napoli",
        category = CategoryType.RESTAURANT,
        visitedDate = "2026/09/01",
        rating = 4,
        memo = ""
    ),
    // 長いメモ・カテゴリなし
    FoodLogUiModel(
        id = 3,
        storeName = "BAKERY GREEN",
        visitedDate = "2026/06/10",
        rating = 3,
        memo = "昔ながらの町のパン屋さん。カレーパンが具だくさんでスパイシー。" +
                "夕方に行くと全品20%オフになっていてお得だった。"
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
