package com.nao.foodlog.ui.home.component

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import com.nao.foodlog.ui.model.CategoryType
import com.nao.foodlog.ui.model.FoodLogUiModel
import com.nao.foodlog.ui.theme.FoodLogTheme
import org.junit.Rule
import org.junit.Test

@Suppress("NonAsciiCharacters")
class FoodLogItemTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun FoodLogItem_店舗情報が読み上げ用ContentDescriptionに設定される() {
        val foodLog = FoodLogUiModel(
            id = 1L,
            storeName = "カフェ青空",
            category = CategoryType.CAFE,
            rating = 4,
            visitedDate = "2026/11/17",
            memo = "テラス席からの眺めが良かった"
        )

        val expectedContentDescription = listOf(
            "カフェ青空の記録。カテゴリ：カフェ。評価：4 / 5。" +
                    "訪問日：2026/11/17。メモ：テラス席からの眺めが良かった。"
        )

        composeTestRule.setContent {
            FoodLogTheme {
                FoodLogItem(foodLog = foodLog, onClick = {})
            }
        }

        composeTestRule
            .onNode(
                matcher = SemanticsMatcher.expectValue(
                    SemanticsProperties.ContentDescription,
                    expectedContentDescription
                ),
                useUnmergedTree = true
            )
            .assertExists()
    }

    @Test
    fun FoodLogItem_カテゴリとメモがない場合_存在しない情報は読み上げに含まれない() {
        val foodLog = FoodLogUiModel(
            id = 2L,
            storeName = "ラーメン屋",
            category = null,
            rating = 3,
            visitedDate = "2026/11/15",
            memo = ""
        )

        composeTestRule.setContent {
            FoodLogTheme {
                FoodLogItem(foodLog = foodLog, onClick = {})
            }
        }

        composeTestRule
            .onNodeWithContentDescription(
                "ラーメン屋の記録。評価：3 / 5。訪問日：2026/11/15。"
            )
            .assertExists()
    }
}
