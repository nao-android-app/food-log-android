package com.nao.foodlog.ui.add

import com.nao.foodlog.testutil.FakeFoodLogRepository
import com.nao.foodlog.testutil.MainDispatcherRule
import com.nao.foodlog.ui.model.CategoryType
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Suppress("NonAsciiCharacters")
class AddFoodLogViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeFoodLogRepository
    private lateinit var viewModel: AddFoodLogViewModel

    private val clock = Clock.fixed(
        Instant.parse("2026-08-24T00:00:00Z"),
        ZoneId.of("Asia/Tokyo")
    )

    private val expectedVisitDate: Long
        get() = LocalDate.now(clock)
            .atStartOfDay(clock.zone)
            .toInstant()
            .toEpochMilli()

    @Before
    fun setup() {
        repository = FakeFoodLogRepository()
        viewModel = AddFoodLogViewModel(
            repository = repository,
            clock = clock
        )
    }

    @Test
    fun 店舗名が空の場合はバリデーションエラーを表示する() = runTest {
        viewModel.saveFoodLog()

        assertTrue(viewModel.uiState.value.storeNameError)
    }

    @Test
    fun 入力が有効な場合は店舗情報を保存する() = runTest {
        viewModel.updateStoreName(" かふぇ青空 ")
        viewModel.updateCategory(CategoryType.CAFE)
        viewModel.updateRating(4)
        viewModel.updateMemo("テストメモ")

        viewModel.saveFoodLog()

        val result = repository.getFoodLogs().first()

        assertEquals(" かふぇ青空 ", result.storeName)
        assertEquals("カフェ青空", result.normalizedStoreName)
        assertEquals("CAFE", result.category)
        assertEquals(4, result.rating)
        assertEquals(expectedVisitDate, result.visitDate)
        assertEquals("テストメモ", result.memo)
    }

    @Test
    fun 任意項目が未入力の場合はデフォルト値で保存する() = runTest {
        viewModel.updateStoreName("カフェ青空")

        viewModel.saveFoodLog()

        val result = repository.getFoodLogs().first()

        assertEquals("カフェ青空", result.storeName)
        assertNull(result.category)
        assertEquals(0, result.rating)
        assertEquals(expectedVisitDate, result.visitDate)
        assertEquals("", result.memo)
    }

    @Test
    fun カテゴリの選択を解除するとselectedCategoryがnullになる() {
        viewModel.updateCategory(CategoryType.CAFE)

        viewModel.updateCategory(null)

        assertNull(viewModel.uiState.value.selectedCategory)
    }

    @Test
    fun 保存に成功した場合はSavedイベントを送信する() = runTest {
        viewModel.updateStoreName("カフェ青空")

        // 購読を開始してからイベントを発生させる
        val savedEvent = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.events.first()
        }

        viewModel.saveFoodLog()

        assertEquals(AddFoodLogEvent.Saved, savedEvent.await())
    }

    @Test
    fun 保存に失敗した場合はSaveFailedイベントを送信する() = runTest {
        repository.shouldFailOnInsert = true
        viewModel.updateStoreName("カフェ青空")

        // 購読を開始してからイベントを発生させる
        val saveFailedEvent = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.events.first()
        }

        viewModel.saveFoodLog()

        assertEquals(AddFoodLogEvent.SaveFailed, saveFailedEvent.await())
        assertFalse(viewModel.uiState.value.isSaving)
    }
}
