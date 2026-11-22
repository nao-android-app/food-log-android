package com.nao.foodlog.ui.home

import com.nao.foodlog.data.local.entity.FoodLog
import com.nao.foodlog.ui.mapper.toUiModel
import com.nao.foodlog.ui.model.CategoryType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@Suppress("NonAsciiCharacters")
class FoodLogMapperTest {

    @Test
    fun カテゴリが設定されている場合_UIモデルに変換できる() {
        val foodLog = createFoodLog(category = "CAFE")

        val result = foodLog.toUiModel()

        assertEquals(CategoryType.CAFE, result.category)
    }

    @Test
    fun カテゴリが未設定の場合_UIモデルのカテゴリも未設定になる() {
        val foodLog = createFoodLog(category = null)

        val result = foodLog.toUiModel()

        assertNull(result.category)
    }

    @Test
    fun 未知のカテゴリの場合_UIモデルのカテゴリも未設定になる() {
        val foodLog = createFoodLog(category = "UNKNOWN")

        val result = foodLog.toUiModel()

        assertNull(result.category)
    }


    @Test
    fun 訪問日が設定されている場合_フォーマットされた日付に変換する() {
        val visitDate = java.time.LocalDate.of(2026, 10, 22)
            .atStartOfDay(java.time.ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        val foodLog = createFoodLog(
            category = "CAFE",
            visitDate = visitDate
        )

        val result = foodLog.toUiModel()

        assertEquals("2026/10/22", result.visitedDate)
    }


    private fun createFoodLog(
        category: String?,
        visitDate: Long = 1L
    ) = FoodLog(
        id = 1L,
        storeName = "カフェ青空",
        normalizedStoreName = "カフェ青空",
        visitDate = visitDate,
        rating = 4,
        memo = "",
        category = category
    )
}
