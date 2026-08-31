package com.nao.foodlog.ui.add

import com.nao.foodlog.MainDispatcherRule
import com.nao.foodlog.data.repository.FakeFoodLogRepository
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class AddViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()
    
    private lateinit var repository: FakeFoodLogRepository
    private lateinit var viewModel: AddViewModel

    private val clock = Clock.fixed(
        Instant.parse("2026-08-24T00:00:00Z"),
        ZoneId.of("Asia/Tokyo")
    )

    @Before
    fun setup() {
        repository = FakeFoodLogRepository()

        viewModel = AddViewModel(
            repository = repository,
            clock = clock
        )
    }

    @Test
    fun saveFoodLog_showsValidationError_whenStoreNameIsBlank() = runTest {
        viewModel.saveFoodLog()

        assertTrue(viewModel.uiState.value.storeNameError)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun saveFoodLog_insertsFoodLog_whenInputIsValid() = runTest {
        viewModel.updateStoreName("カフェ青空")
        viewModel.updateRating(4)
        viewModel.updateMemo("テストメモ")

        viewModel.saveFoodLog()
        advanceUntilIdle()
        val result = repository.getFoodLogs().first()

        assertEquals("カフェ青空", result.storeName)

        val expectedVisitDate = LocalDate.now(clock)
            .atStartOfDay(clock.zone)
            .toInstant()
            .toEpochMilli()

        assertEquals(expectedVisitDate, result.visitDate)
        assertEquals(4, result.rating)
        assertEquals("テストメモ", result.memo)
    }

    @Test
    fun saveFoodLog_emitsSavedEvent_whenSaveSucceeds() = runTest {
        viewModel.updateStoreName("カフェ青空")

        // 購読を開始してからイベントを発生させる
        val savedEvent = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.events.first()
        }

        viewModel.saveFoodLog()

        assertEquals(AddEvent.Saved, savedEvent.await())
    }

    @Test
    fun saveFoodLog_emitsSaveFailedEvent_whenSaveFails() = runTest {
        repository.shouldFailOnInsert = true
        viewModel.updateStoreName("カフェ青空")

        // 購読を開始してからイベントを発生させる
        val saveFailedEvent = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.events.first()
        }

        viewModel.saveFoodLog()

        assertEquals(AddEvent.SaveFailed, saveFailedEvent.await())
        // isSavingがfalseになることも確認
        assertFalse(viewModel.uiState.value.isSaving)
    }
}
