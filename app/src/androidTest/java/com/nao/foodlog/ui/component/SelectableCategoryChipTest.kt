package com.nao.foodlog.ui.component

import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.nao.foodlog.ui.model.CategoryType
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@Suppress("NonAsciiCharacters")
class SelectableCategoryChipTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun カテゴリが選択されている場合_選択状態のSemanticsが設定される() {
        composeTestRule.setContent {
            SelectableCategoryChip(
                category = CategoryType.CAFE,
                isSelected = true,
                onClick = {}
            )
        }

        composeTestRule
            .onNodeWithText("カフェ")
            .assertIsSelected()
    }

    @Test
    fun カテゴリが選択されていない場合_未選択状態のSemanticsが設定される() {
        composeTestRule.setContent {
            SelectableCategoryChip(
                category = CategoryType.CAFE,
                isSelected = false,
                onClick = {}
            )
        }

        composeTestRule
            .onNodeWithText("カフェ")
            .assertIsNotSelected()
    }

    @Test
    fun カテゴリをタップした場合_クリックイベントが通知される() {
        var clicked = false

        composeTestRule.setContent {
            SelectableCategoryChip(
                category = CategoryType.CAFE,
                isSelected = false,
                onClick = { clicked = true }
            )
        }

        composeTestRule
            .onNodeWithText("カフェ")
            .performClick()

        assertTrue(clicked)
    }
}
