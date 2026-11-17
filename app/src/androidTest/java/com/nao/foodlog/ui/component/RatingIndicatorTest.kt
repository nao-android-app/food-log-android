package com.nao.foodlog.ui.component

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import com.nao.foodlog.ui.home.component.RatingIndicator
import org.junit.Rule
import org.junit.Test

@Suppress("NonAsciiCharacters")
class RatingIndicatorTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun 評価値がContentDescriptionに設定される() {
        composeTestRule.setContent {
            RatingIndicator(rating = 3)
        }

        composeTestRule
            .onNodeWithContentDescription(
                "評価：3 / 5。",
                useUnmergedTree = true
            )
            .assertExists()
    }
}
