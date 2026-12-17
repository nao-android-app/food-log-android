package com.nao.foodlog.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.nao.foodlog.navigation.HomeSnackbarEvent
import com.nao.foodlog.testutil.createFoodLogUiModel
import com.nao.foodlog.testutil.sampleVisitDateMillis
import com.nao.foodlog.ui.add.AddFoodLogScreen
import com.nao.foodlog.ui.add.AddFoodLogUiState
import com.nao.foodlog.ui.detail.FoodLogDetailContentState
import com.nao.foodlog.ui.detail.FoodLogDetailScreen
import com.nao.foodlog.ui.detail.FoodLogDetailUiState
import com.nao.foodlog.ui.edit.EditFoodLogContentState
import com.nao.foodlog.ui.edit.EditFoodLogScreen
import com.nao.foodlog.ui.edit.EditFoodLogUiState
import com.nao.foodlog.ui.home.HomeContentState
import com.nao.foodlog.ui.home.HomeScreen
import com.nao.foodlog.ui.home.HomeUiState
import com.nao.foodlog.ui.theme.FoodLogTheme
import org.junit.Rule
import org.junit.Test

@Suppress("NonAsciiCharacters")
class SnackbarAccessibilityTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun 追加成功時_SnackbarのLiveRegionがPoliteに設定される() {
        composeTestRule.setContent {
            FoodLogTheme {
                HomeScreen(
                    uiState = HomeUiState(
                        contentState = HomeContentState.Empty
                    ),
                    onFoodLogClick = {},
                    onAddClick = {},
                    onQueryChange = {},
                    snackbarEvent = HomeSnackbarEvent.Added,
                    onSnackbarShown = {}
                )
            }
        }

        // Snackbarのメッセージが表示される
        composeTestRule
            .onNodeWithText("記録を追加しました")
            .assertIsDisplayed()
        
        // LiveRegionがPoliteに設定されている
        assertSnackbarHostIsPolite()
    }

    @Test
    fun 削除成功時_Snackbarに削除完了メッセージが表示される() {
        composeTestRule.setContent {
            FoodLogTheme {
                HomeScreen(
                    uiState = HomeUiState(
                        contentState = HomeContentState.Empty
                    ),
                    onFoodLogClick = {},
                    onAddClick = {},
                    onQueryChange = {},
                    snackbarEvent = HomeSnackbarEvent.Deleted,
                    onSnackbarShown = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("記録を削除しました")
            .assertIsDisplayed()
    }

    @Test
    fun 追加画面のSnackbarHostのLiveRegionがPoliteに設定される() {
        val snackbarHostState = SnackbarHostState()

        composeTestRule.setContent {
            FoodLogTheme {
                AddFoodLogScreen(
                    uiState = AddFoodLogUiState(
                        selectedDate = sampleVisitDateMillis()
                    ),
                    onStoreNameChanged = {},
                    onCategorySelected = {},
                    onVisitDateChanged = {},
                    onRatingChanged = {},
                    onMemoChanged = {},
                    onSaveClick = {},
                    onBackClick = {},
                    snackbarHostState = snackbarHostState
                )
            }
        }

        assertSnackbarHostIsPolite()
    }

    @Test
    fun 詳細画面のSnackbarHostのLiveRegionがPoliteに設定される() {
        val snackbarHostState = SnackbarHostState()

        composeTestRule.setContent {
            FoodLogTheme {
                FoodLogDetailScreen(
                    uiState = FoodLogDetailUiState(
                        contentState = FoodLogDetailContentState.Content(
                            foodLog = createFoodLogUiModel()
                        )
                    ),
                    onBackClick = {},
                    onEditClick = {},
                    onDeleteClick = {},
                    snackbarHostState = snackbarHostState
                )
            }
        }

        assertSnackbarHostIsPolite()
    }

    @Test
    fun 編集画面のSnackbarHostのLiveRegionがPoliteに設定される() {
        val snackbarHostState = SnackbarHostState()

        composeTestRule.setContent {
            FoodLogTheme {
                EditFoodLogScreen(
                    contentState = EditFoodLogUiState(
                        EditFoodLogContentState.Content(
                            storeName = "カフェ青空",
                            selectedDate = sampleVisitDateMillis()
                        )
                    ),
                    onStoreNameChanged = {},
                    onCategorySelected = {},
                    onVisitDateChanged = {},
                    onRatingChanged = {},
                    onMemoChanged = {},
                    onUpdateClick = {},
                    onBackClick = {},
                    snackbarHostState = snackbarHostState
                )
            }
        }

        assertSnackbarHostIsPolite()
    }

    private fun politeSnackbarHostMatcher() =
        SemanticsMatcher
            .expectValue(
                SemanticsProperties.LiveRegion,
                LiveRegionMode.Polite
            )
            // Material3のSnackbar内部のSemanticsと区別するため、
            // PaneTitleが未設定のノードを取得する
            .and(
                SemanticsMatcher.keyNotDefined(
                    SemanticsProperties.PaneTitle
                )
            )

    private fun assertSnackbarHostIsPolite() {
        composeTestRule
            .onNode(
                matcher = politeSnackbarHostMatcher(),
                useUnmergedTree = true
            )
            .assertExists()
    }
}
