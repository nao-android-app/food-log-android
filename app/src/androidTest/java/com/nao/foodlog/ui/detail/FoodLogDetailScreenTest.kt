package com.nao.foodlog.ui.detail

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.tryPerformAccessibilityChecks
import com.nao.foodlog.testutil.createFoodLogUiModel
import com.nao.foodlog.ui.theme.FoodLogTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@Suppress("NonAsciiCharacters")
class FoodLogDetailScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun FoodLogDetailScreenのアクセシビリティチェック() {
        setContent()

        composeTestRule.enableAccessibilityChecks()

        composeTestRule.onRoot().tryPerformAccessibilityChecks()
    }

    @Test
    fun 削除確認ダイアログのアクセシビリティチェック() {
        setContent()

        composeTestRule
            .onNodeWithText("記録を削除")
            .performClick()

        composeTestRule
            .onRoot()
            .tryPerformAccessibilityChecks()
    }

    @Test
    fun 戻るボタンをタップするとコールバックを呼び出す() {
        var backClickCount = 0

        setContent(
            onBackClick = {
                backClickCount++
            }
        )

        composeTestRule
            .onNodeWithContentDescription("戻る")
            .performClick()

        assertEquals(1, backClickCount)
    }

    @Test
    fun 編集ボタンをタップするとコールバックを呼び出す() {
        var editClickCount = 0

        setContent(
            onEditClick = {
                editClickCount++
            }
        )

        composeTestRule
            .onNodeWithContentDescription("記録を編集")
            .performClick()

        assertEquals(1, editClickCount)
    }

    @Test
    fun 削除ボタンをタップすると確認ダイアログが表示される() {
        setContent()

        composeTestRule
            .onNodeWithText("記録を削除")
            .performClick()

        composeTestRule
            .onNodeWithText("記録を削除しますか？")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("削除した記録は元に戻せません。")
            .assertIsDisplayed()
    }

    @Test
    fun キャンセルをタップすると確認ダイアログが閉じる() {
        setContent()

        composeTestRule
            .onNodeWithText("記録を削除")
            .performClick()

        composeTestRule
            .onNodeWithText("キャンセル")
            .performClick()

        composeTestRule
            .onNodeWithText("記録を削除しますか？")
            .assertDoesNotExist()
    }

    @Test
    fun 削除を確定すると削除コールバックを呼び出す() {
        var deleteClickCount = 0

        setContent(
            onDeleteClick = {
                deleteClickCount++
            }
        )

        composeTestRule
            .onNodeWithText("記録を削除")
            .performClick()

        composeTestRule
            .onNodeWithText("削除")
            .performClick()

        assertEquals(1, deleteClickCount)

        composeTestRule
            .onNodeWithText("記録を削除しますか？")
            .assertDoesNotExist()
    }

    @Test
    fun 削除中は削除ボタンが無効になる() {
        setContent(isDeleting = true)

        composeTestRule
            .onNodeWithText("削除中…")
            .assertIsDisplayed()
            .assertIsNotEnabled()
    }

    private fun setContent(
        isDeleting: Boolean = false,
        onBackClick: () -> Unit = {},
        onEditClick: () -> Unit = {},
        onDeleteClick: () -> Unit = {}
    ) {
        composeTestRule.setContent {
            FoodLogTheme {
                FoodLogDetailScreen(
                    foodLog = createFoodLogUiModel(),
                    isDeleting = isDeleting,
                    onBackClick = onBackClick,
                    onEditClick = onEditClick,
                    onDeleteClick = onDeleteClick,
                    snackbarHostState = SnackbarHostState()
                )
            }
        }
    }
}
