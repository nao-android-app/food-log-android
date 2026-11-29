package com.nao.foodlog.ui.home.component

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import com.nao.foodlog.testutil.createFoodLogUiModel
import com.nao.foodlog.ui.theme.FoodLogTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@Suppress("NonAsciiCharacters")
class FoodLogItemTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun 記録の情報がContentDescriptionに設定される() {
        val expectedContentDescription = listOf(
            "カフェ青空の記録。カテゴリ：カフェ。評価：4 / 5。" +
                    "訪問日：2026/12/31。メモ：テラス席からの眺めが良かった。"
        )

        composeTestRule.setContent {
            FoodLogTheme {
                FoodLogItem(foodLog = createFoodLogUiModel(), onClick = {})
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
    fun カテゴリとメモがない場合_存在しない情報は読み上げに含まれない() {
        val foodLog = createFoodLogUiModel(
            id = 2L,
            storeName = "喫茶こもれび",
            category = null,
            rating = 3,
            visitedDate = "2027/01/30",
            memo = ""
        )

        composeTestRule.setContent {
            FoodLogTheme {
                FoodLogItem(foodLog = foodLog, onClick = {})
            }
        }

        composeTestRule
            .onNodeWithContentDescription(
                "喫茶こもれびの記録。評価：3 / 5。訪問日：2027/01/30。"
            )
            .assertExists()
    }

    @Test
    fun 記録をタップするとクリックコールバックを呼び出す() {
        var clicked = false

        composeTestRule.setContent {
            FoodLogTheme {
                FoodLogItem(
                    foodLog = createFoodLogUiModel(),
                    onClick = {
                        clicked = true
                    }
                )
            }
        }

        composeTestRule
            .onNodeWithContentDescription(
                "カフェ青空の記録。カテゴリ：カフェ。評価：4 / 5。訪問日：2026/12/31。メモ：テラス席からの眺めが良かった。"
            )
            .performClick()

        assertTrue(clicked)
    }
}
