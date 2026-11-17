package com.nao.foodlog.ui.add.component

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

@Suppress("NonAsciiCharacters")
class VisitDateFieldTest {

    @get:Rule
    val composeTestRule = createComposeRule()


    @Test
    fun 訪問日フィールド_Buttonロールとクリックアクションが設定される() {
        composeTestRule.setContent {
            VisitDateField(
                visitDate = "2026/11/16",
                onDateSelected = {}
            )
        }

        composeTestRule
            .onNodeWithContentDescription("訪問日：2026/11/16。")
            .assert(
                SemanticsMatcher.expectValue(
                    SemanticsProperties.Role,
                    Role.Button
                )
            )
            .assertHasClickAction()
    }


    @Test
    fun 訪問日フィールドをクリックした場合_DatePickerが表示される() {
        composeTestRule.setContent {
            VisitDateField(
                visitDate = "2026/11/16",
                onDateSelected = {}
            )
        }

        composeTestRule
            .onNodeWithContentDescription("訪問日：2026/11/16。")
            .performClick()

        composeTestRule
            .onNode(isDialog())
            .assertExists()
    }
}
