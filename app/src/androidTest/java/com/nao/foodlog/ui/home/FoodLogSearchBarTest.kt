package com.nao.foodlog.ui.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.input.TextFieldValue
import com.nao.foodlog.ui.home.component.FoodLogSearchBar
import com.nao.foodlog.ui.theme.FoodLogTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@Suppress("NonAsciiCharacters")
class FoodLogSearchBarTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun 入力文字列がある場合_クリアボタンをタップすると検索文字列が空になる() {
        var clearedValue: TextFieldValue? = null

        composeTestRule.setContent {
            FoodLogTheme {
                FoodLogSearchBar(
                    value = TextFieldValue("青空"),
                    onValueChange = {
                        clearedValue = it
                    }
                )
            }
        }

        composeTestRule
            .onNodeWithContentDescription("検索条件をクリア")
            .assertIsDisplayed()
            .performClick()

        assertEquals(
            "",
            clearedValue?.text
        )
    }
}
