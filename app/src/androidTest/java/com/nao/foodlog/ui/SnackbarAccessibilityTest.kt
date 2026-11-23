package com.nao.foodlog.ui

import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.nao.foodlog.navigation.HomeSnackbarEvent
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
    fun 保存成功時_SnackbarのLiveRegionがPoliteに設定される() {
        composeTestRule.setContent {
            FoodLogTheme {
                HomeScreen(
                    uiState = HomeUiState(
                        contentState = HomeContentState.Empty
                    ),
                    onFoodLogClick = {},
                    onAddClick = {},
                    onQueryChange = {},
                    snackbarEvent = HomeSnackbarEvent.Saved,
                    onSnackbarShown = {}
                )
            }
        }

        // Snackbarのメッセージが表示される
        composeTestRule
            .onNodeWithText("記録を追加しました")
            .assertIsDisplayed()

        // LiveRegionがPoliteに設定されている
        composeTestRule
            .onNode(
                matcher = SemanticsMatcher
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
                    ),
                useUnmergedTree = true
            )
            .assertExists()
    }
}
