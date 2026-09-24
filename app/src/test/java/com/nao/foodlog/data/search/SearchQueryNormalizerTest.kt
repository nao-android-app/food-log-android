package com.nao.foodlog.data.search

import org.junit.Assert.assertEquals
import org.junit.Test

@Suppress("NonAsciiCharacters")
class SearchQueryNormalizerTest {

    private data class TestCase(
        val name: String,
        val input: String,
        val expected: String
    )

    private val testCases = listOf(
        TestCase(
            name = "前後の空白を除去できる",
            input = " カフェ ",
            expected = "カフェ"
        ),
        TestCase(
            name = "空白のみの場合_空文字になる",
            input = "   ",
            expected = ""
        ),
        TestCase(
            name = "大文字を小文字に変換できる",
            input = "CAFE",
            expected = "cafe"
        ),
        TestCase(
            name = "全角英字を半角英字に変換できる",
            input = "ＣＡＦＥ",
            expected = "cafe"
        ),
        TestCase(
            name = "半角カタカナを全角カタカナに変換できる",
            input = "ｶﾌｪ",
            expected = "カフェ"
        ),
        TestCase(
            name = "ひらがなをカタカナに変換できる",
            input = "かふぇ",
            expected = "カフェ"
        ),
        TestCase(
            name = "長音記号の表記揺れを統一できる",
            input = "ケｰキ",
            expected = "ケーキ"
        )
    )

    @Test
    fun 検索文字列を正規化できる() {
        testCases.forEach { testCase ->
            assertEquals(
                testCase.name,
                testCase.expected,
                normalizeSearchQuery(testCase.input)
            )
        }
    }
}
