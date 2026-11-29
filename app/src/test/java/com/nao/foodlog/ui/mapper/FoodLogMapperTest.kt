package com.nao.foodlog.ui.mapper

import com.nao.foodlog.testutil.createFoodLog
import com.nao.foodlog.ui.model.CategoryType
import org.junit.Assert
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

@Suppress("NonAsciiCharacters")
class FoodLogMapperTest {

    @Test
    fun 各項目がUIモデルに変換される() {
        val foodLog = createFoodLog(
            id = 123L,
            storeName = "喫茶こもれび",
            rating = 5,
            memo = "落ち着いた雰囲気で居心地が良かった"
        )

        val result = foodLog.toUiModel()

        assertEquals(123L, result.id)
        assertEquals("喫茶こもれび", result.storeName)
        assertEquals(5, result.rating)
        assertEquals("落ち着いた雰囲気で居心地が良かった", result.memo)
    }

    @Test
    fun カテゴリが設定されている場合_対応するCategoryTypeに変換される() {
        val foodLog = createFoodLog(category = "CAFE")

        val result = foodLog.toUiModel()

        Assert.assertEquals(CategoryType.CAFE, result.category)
    }

    @Test
    fun カテゴリが未設定の場合_UIモデルのカテゴリも未設定になる() {
        val foodLog = createFoodLog(category = null)

        val result = foodLog.toUiModel()

        Assert.assertNull(result.category)
    }

    @Test
    fun 未知のカテゴリの場合_UIモデルのカテゴリも未設定になる() {
        val foodLog = createFoodLog(category = "UNKNOWN")

        val result = foodLog.toUiModel()

        Assert.assertNull(result.category)
    }

    @Test
    fun 訪問日が設定されている場合_yyyy_MM_dd形式に変換される() {
        val visitDate = LocalDate.of(2026, 10, 22)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        val foodLog = createFoodLog(
            category = "CAFE",
            visitDate = visitDate
        )

        val result = foodLog.toUiModel()

        Assert.assertEquals("2026/10/22", result.visitedDate)
    }
}
