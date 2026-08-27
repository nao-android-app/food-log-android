package com.nao.foodlog.ui.home

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nao.foodlog.data.local.AppDatabase
import com.nao.foodlog.data.local.entity.FoodLog
import com.nao.foodlog.data.repository.FoodLogRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeViewModelTest {

    private lateinit var database: AppDatabase
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            context = ApplicationProvider.getApplicationContext(),
            klass = AppDatabase::class.java
        ).build()

        val repository = FoodLogRepositoryImpl(database.foodLogDao())

        viewModel = HomeViewModel(repository)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun uiState_containsAllFoodLogs_whenQueryIsEmpty() = runTest {
        insertSampleFoodLogs()

        val result = viewModel.uiState.first {
            it.query.isEmpty() && it.foodLogs.size == 2
        }

        assertEquals(
            "喫茶こもれび",
            result.foodLogs[0].storeName
        )
        assertEquals(
            "カフェ青空",
            result.foodLogs[1].storeName
        )
    }

    @Test
    fun uiState_containsMatchingFoodLogs_whenQueryMatches() = runTest {
        insertSampleFoodLogs()

        viewModel.updateQuery("青空")
        val result = viewModel.uiState.first {
            it.query == "青空" && it.foodLogs.size == 1
        }

        assertEquals(
            "カフェ青空",
            result.foodLogs.first().storeName
        )
    }

    @Test
    fun uiState_containsEmptyList_whenQueryDoesNotMatch() = runTest {
        insertSampleFoodLogs()

        viewModel.updateQuery("ラーメン")
        val result = viewModel.uiState.first {
            it.query == "ラーメン" && it.foodLogs.isEmpty()
        }

        assertTrue(result.foodLogs.isEmpty())
    }

    @Test
    fun uiState_containsAllFoodLogs_whenQueryIsCleared() = runTest {
        insertSampleFoodLogs()

        viewModel.updateQuery("青空")
        viewModel.uiState.first {
            it.query == "青空" && it.foodLogs.size == 1
        }
        viewModel.updateQuery("")
        val result = viewModel.uiState.first {
            it.query.isEmpty() && it.foodLogs.size == 2
        }

        assertEquals(
            "喫茶こもれび",
            result.foodLogs[0].storeName
        )
        assertEquals(
            "カフェ青空",
            result.foodLogs[1].storeName
        )
    }

    private suspend fun insertSampleFoodLogs() {
        database.foodLogDao().insert(
            FoodLog(
                storeName = "カフェ青空",
                visitDate = 1L,
                rating = 4,
                memo = ""
            )
        )
        database.foodLogDao().insert(
            FoodLog(
                storeName = "喫茶こもれび",
                visitDate = 2L,
                rating = 3,
                memo = ""
            )
        )
    }
}
