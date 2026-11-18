package com.nao.foodlog.ui.add.component

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test

@Suppress("NonAsciiCharacters")
class CommonOutlinedTextFieldTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun 入力エラーがある場合_ErrorSemanticsが設定される() {
        val errorMessage = "店舗名を入力してください"

        composeTestRule.setContent {
            CommonOutlinedTextField(
                value = "",
                onValueChange = {},
                label = "店舗名",
                supportingText = errorMessage,
                isError = true
            )
        }

        composeTestRule
            .onNode(hasSetTextAction())
            .assert(
                SemanticsMatcher.expectValue(
                    SemanticsProperties.Error,
                    errorMessage
                )
            )
    }
}
