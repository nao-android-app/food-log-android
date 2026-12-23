package com.nao.foodlog.ui.add.component

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.nao.foodlog.testutil.sampleVisitDateMillis
import com.nao.foodlog.testutil.toLocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

@Suppress("NonAsciiCharacters")
class VisitDateFieldTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun 訪問日フィールド_Buttonロールとクリックアクションが設定される() {
        composeTestRule.setContent {
            VisitDateField(
                visitDate = sampleVisitDateMillis(),
                onDateSelected = {}
            )
        }

        composeTestRule
            .onNodeWithText("2027/01/01")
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
                visitDate = sampleVisitDateMillis(),
                onDateSelected = {}
            )
        }

        composeTestRule
            .onNodeWithText("2027/01/01")
            .performClick()

        composeTestRule
            .onNode(isDialog())
            .assertExists()
    }

    @Test
    fun DatePickerで日付を選択して保存した場合_コールバックを呼び出す() {
        var changedDate: Long? = null

        composeTestRule.setContent {
            VisitDateField(
                visitDate = sampleVisitDateMillis(),
                onDateSelected = { changedDate = it }
            )
        }

        composeTestRule
            .onNodeWithText("2027/01/01")
            .performClick()

        composeTestRule
            .onNodeWithText("2027年1月15日金曜日")
            .performClick()

        composeTestRule
            .onNodeWithText("保存")
            .performClick()

        assertNotNull(changedDate)
        assertEquals(
            LocalDate.of(2027, 1, 15),
            toLocalDate(changedDate!!)
        )
    }
}
