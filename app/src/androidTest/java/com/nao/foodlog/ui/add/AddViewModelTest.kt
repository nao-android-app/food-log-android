package com.nao.foodlog.ui.add

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nao.foodlog.data.local.AppDatabase
import com.nao.foodlog.data.local.entity.FoodLog
import com.nao.foodlog.data.repository.FoodLogRepository
import com.nao.foodlog.data.repository.FoodLogRepositoryImpl
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@RunWith(AndroidJUnit4::class)
class AddViewModelTest {
    private lateinit var database: AppDatabase
    private lateinit var viewModel: AddViewModel

    private val clock = Clock.fixed(
        Instant.parse("2026-08-24T00:00:00Z"),
        ZoneId.of("Asia/Tokyo")
    )

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            context = ApplicationProvider.getApplicationContext(),
            klass = AppDatabase::class.java
        ).build()

        val repository = FoodLogRepositoryImpl(
            database.foodLogDao()
        )

        viewModel = AddViewModel(
            repository = repository,
            clock = clock
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun saveFoodLog_showsValidationError_whenStoreNameIsBlank() = runTest {
        viewModel.saveFoodLog()

        assertTrue(viewModel.uiState.value.storeNameError)
    }

    @Test
    fun saveFoodLog_insertsFoodLog_whenInputIsValid() = runTest {
        viewModel.updateStoreName("カフェ青空")
        viewModel.updateRating(4)
        viewModel.updateMemo("テストメモ")

        viewModel.saveFoodLog()

        val result = database.foodLogDao()
            .search("カフェ青空")
            .first { it.size == 1 }

        assertEquals(1, result.size)

        val foodLog = result.first()
        assertEquals("カフェ青空", foodLog.storeName)

        val expectedVisitDate = LocalDate.now(clock)
            .atStartOfDay(clock.zone)
            .toInstant()
            .toEpochMilli()

        assertEquals(expectedVisitDate, foodLog.visitDate)
        assertEquals(4, foodLog.rating)
        assertEquals("テストメモ", foodLog.memo)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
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

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun saveFoodLog_emitsSaveFailedEvent_whenSaveFails() = runTest {
        val failedViewModel = AddViewModel(
            repository = FakeFailedFoodLogRepository(),
            clock = clock
        )
        failedViewModel.updateStoreName("カフェ青空")

        // 購読を開始してからイベントを発生させる
        val saveFailedEvent = async(start = CoroutineStart.UNDISPATCHED) {
            failedViewModel.events.first()
        }

        failedViewModel.saveFoodLog()

        assertEquals(AddEvent.SaveFailed, saveFailedEvent.await())
        assertFalse(failedViewModel.uiState.value.isSaving)
    }

    private class FakeFailedFoodLogRepository : FoodLogRepository {
        override suspend fun insert(foodLog: FoodLog) {
            throw IllegalStateException()
        }

        override fun search(query: String): Flow<List<FoodLog>> =
            emptyFlow()
    }
}
