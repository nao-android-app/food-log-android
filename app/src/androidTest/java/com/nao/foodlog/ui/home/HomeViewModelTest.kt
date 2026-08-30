package com.nao.foodlog.ui.home

import com.nao.foodlog.MainDispatcherRule
import com.nao.foodlog.data.local.entity.FoodLog
import com.nao.foodlog.data.repository.FakeFoodLogRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeFoodLogRepository
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setup() {
        repository = FakeFoodLogRepository()
        viewModel = HomeViewModel(repository)
    }

    @Test
    fun uiState_containsAllFoodLogs_whenQueryIsEmpty() = runTest {
        insertSampleFoodLogs()

        val result = viewModel.uiState.first {
            it.query.isEmpty() && it.foodLogs.size == 2
        }

        assertEquals(
            "カフェ青空",
            result.foodLogs[0].storeName
        )
        assertEquals(
            "喫茶こもれび",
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
            "カフェ青空",
            result.foodLogs[0].storeName
        )
        assertEquals(
            "喫茶こもれび",
            result.foodLogs[1].storeName
        )
    }

    private fun insertSampleFoodLogs() {
        repository.setFoodLogs(
            listOf(
                FoodLog(
                    id = 1,
                    storeName = "カフェ青空",
                    visitDate = 1L,
                    rating = 4,
                    memo = ""
                ),
                FoodLog(
                    id = 2,
                    storeName = "喫茶こもれび",
                    visitDate = 2L,
                    rating = 3,
                    memo = ""
                )
            )
        )
    }
}
