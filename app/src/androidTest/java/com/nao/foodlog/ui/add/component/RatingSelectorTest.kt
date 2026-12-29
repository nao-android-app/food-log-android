package com.nao.foodlog.ui.add.component

import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@Suppress("NonAsciiCharacters")
class RatingSelectorTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun 選択されている場合_選択状態のSemanticsが設定される() {
        composeTestRule.setContent {
            RatingSelector(
                rating = 3,
                onRatingChanged = {}
            )
        }

        composeTestRule
            .onNodeWithContentDescription("評価を3 / 5に設定")
            .assertIsSelected()
    }

    @Test
    fun 未選択の場合_未選択状態のSemanticsが設定される() {
        composeTestRule.setContent {
            RatingSelector(
                rating = 3,
                onRatingChanged = {}
            )
        }

        composeTestRule
            .onNodeWithContentDescription("評価を2 / 5に設定")
            .assertIsNotSelected()
    }

    @Test
    fun アイコンをタップした場合_選択した値が通知される() {
        var selectedRating = 0

        composeTestRule.setContent {
            RatingSelector(
                rating = 0,
                onRatingChanged = { selectedRating = it }
            )
        }

        composeTestRule
            .onNodeWithContentDescription("評価を4 / 5に設定")
            .performClick()

        assertEquals(4, selectedRating)
    }
}
