package com.nao.foodlog.ui.edit

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.tryPerformAccessibilityChecks
import com.nao.foodlog.testutil.sampleVisitDateMillis
import com.nao.foodlog.ui.model.CategoryType
import com.nao.foodlog.ui.theme.FoodLogTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Suppress("NonAsciiCharacters")
class EditFoodLogScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun 編集画面のアクセシビリティチェック() {
        setContent()

        composeTestRule.enableAccessibilityChecks()

        composeTestRule.onRoot().tryPerformAccessibilityChecks()
    }

    @Test
    fun 編集画面_初期値を表示する() {
        setContent()

        // 店舗名・メモ
        composeTestRule.onNodeWithText("カフェ青空").assertIsDisplayed()
        composeTestRule.onNodeWithText("テストメモ").assertIsDisplayed()

        // カテゴリ
        composeTestRule.onNodeWithText("カフェ").assertIsSelected()

        // 訪問日
        composeTestRule
            .onNodeWithContentDescription("訪問日：2027/01/01")
            .assertIsDisplayed()

        // 評価
        composeTestRule
            .onNodeWithContentDescription("評価を4 / 5に設定")
            .assertIsSelected()
    }

    @Test
    fun 読み込み中はローディングを表示する() {
        setContent(
            contentState = EditFoodLogContentState.Loading
        )

        composeTestRule
            .onNode(
                SemanticsMatcher.keyIsDefined(
                    SemanticsProperties.ProgressBarRangeInfo
                )
            )
            .assertExists()
    }

    @Test
    fun 記録が存在しない場合_メッセージを表示する() {
        setContent(
            contentState = EditFoodLogContentState.NotFound
        )

        composeTestRule
            .onNodeWithText("編集する記録が見つかりません")
            .assertIsDisplayed()
    }

    @Test
    fun 取得に失敗した場合_エラーメッセージを表示する() {
        setContent(
            contentState = EditFoodLogContentState.Error
        )

        composeTestRule
            .onNodeWithText("記録の取得に失敗しました")
            .assertIsDisplayed()
    }

    @Test
    fun 店舗名が空の場合_エラーメッセージを表示する() {
        setContent(
            contentState = EditFoodLogContentState.Content(
                selectedDate = sampleVisitDateMillis(),
                showValidationError = true
            )
        )

        composeTestRule
            .onNodeWithText("店舗名を入力してください")
            .assertIsDisplayed()
    }

    @Test
    fun 店舗名を変更するとコールバックを呼び出す() {
        var changedValue: String? = null

        setContent(
            onStoreNameChanged = { changedValue = it }
        )

        composeTestRule.onNodeWithText("カフェ青空")
            .performTextReplacement("新しい店舗名")

        assertEquals("新しい店舗名", changedValue)
    }

    @Test
    fun カテゴリを変更するとコールバックを呼び出す() {
        var selectedCategory: CategoryType? = null

        setContent(
            onCategorySelected = { selectedCategory = it }
        )

        composeTestRule.onNodeWithText("飲食店")
            .performClick()

        assertEquals(CategoryType.RESTAURANT, selectedCategory)
    }

    @Test
    fun 訪問日を変更するとコールバックを呼び出す() {
        var changedDate: Long? = null

        setContent(
            onVisitDateChanged = { changedDate = it }
        )

        // 訪問日フィールドをタップ
        composeTestRule
            .onNodeWithContentDescription("訪問日：2027/01/01")
            .performClick()

        composeTestRule
            .onNode(isDialog(), useUnmergedTree = true)
            .assertIsDisplayed()

        // 日付ピッカーで15日を選択
        composeTestRule
            .onNodeWithText("2027年1月15日金曜日")
            .performClick()

        // 保存
        composeTestRule.onNodeWithText("保存")
            .performClick()

        assertNotNull(changedDate)
        assertEquals(
            LocalDate.of(2027, 1, 15),
            Instant.ofEpochMilli(changedDate!!)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
        )
    }

    @Test
    fun 評価を変更するとコールバックを呼び出す() {
        var changedRating: Int? = null

        setContent(
            onRatingChanged = { changedRating = it }
        )

        composeTestRule
            .onNodeWithContentDescription("評価を5 / 5に設定")
            .performClick()

        assertEquals(5, changedRating)
    }


    @Test
    fun メモを変更するとコールバックを呼び出す() {
        var changedMemo: String? = null

        setContent(
            onMemoChanged = { changedMemo = it }
        )

        composeTestRule.onNodeWithText("テストメモ")
            .performTextReplacement("変更後のメモ")

        assertEquals("変更後のメモ", changedMemo)
    }

    @Test
    fun 更新中は更新ボタンが無効になる() {
        setContent(
            contentState = EditFoodLogContentState.Content(
                storeName = "カフェ青空",
                selectedDate = sampleVisitDateMillis(),
                isUpdating = true
            )
        )

        composeTestRule
            .onNodeWithText("更新中…")
            .assertIsDisplayed()
            .assertIsNotEnabled()
    }

    @Test
    fun 更新ボタンをタップするとコールバックを呼び出す() {
        var updateClickCount = 0

        setContent(
            onUpdateClick = {
                updateClickCount++
            }
        )

        composeTestRule
            .onNodeWithText("更新")
            .performClick()

        assertEquals(1, updateClickCount)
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

    private fun setContent(
        contentState: EditFoodLogContentState =
            EditFoodLogContentState.Content(
                storeName = "カフェ青空",
                selectedCategory = CategoryType.CAFE,
                selectedDate = sampleVisitDateMillis(),
                rating = 4,
                memo = "テストメモ"
            ),
        onStoreNameChanged: (String) -> Unit = {},
        onCategorySelected: (CategoryType?) -> Unit = {},
        onVisitDateChanged: (Long) -> Unit = {},
        onRatingChanged: (Int) -> Unit = {},
        onMemoChanged: (String) -> Unit = {},
        onUpdateClick: () -> Unit = {},
        onBackClick: () -> Unit = {}
    ) {
        composeTestRule.setContent {
            FoodLogTheme {
                EditFoodLogScreen(
                    contentState = EditFoodLogUiState(contentState),
                    onStoreNameChanged = onStoreNameChanged,
                    onCategorySelected = onCategorySelected,
                    onVisitDateChanged = onVisitDateChanged,
                    onRatingChanged = onRatingChanged,
                    onMemoChanged = onMemoChanged,
                    onUpdateClick = onUpdateClick,
                    onBackClick = onBackClick,
                    snackbarHostState = SnackbarHostState()
                )
            }
        }
    }
}
