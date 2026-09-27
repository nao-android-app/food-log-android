package com.nao.foodlog.ui.home

import com.nao.foodlog.data.local.entity.FoodLog
import com.nao.foodlog.testutil.FakeFoodLogRepository
import com.nao.foodlog.testutil.MainDispatcherRule
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.time.Duration.Companion.milliseconds

@Suppress("NonAsciiCharacters")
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
    fun クエリが空の場合_全ての飲食店ログを取得できる() = runTest {
        insertSampleFoodLogs()

        val result = viewModel.uiState.first {
            it.query.isEmpty() && it.foodLogs.size == 2
        }

        assertEquals("カフェ青空", result.foodLogs[0].storeName)
        assertEquals("喫茶こもれび", result.foodLogs[1].storeName)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun 検索文字列を入力してから300ms経過するまで検索条件を更新しない() = runTest {
        val uiState = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.uiState.first {
                it.query == "青空"
            }
        }

        viewModel.updateQuery("青空")

        advanceTimeBy(299.milliseconds)
        assertEquals("", viewModel.uiState.value.query)

        advanceTimeBy(1.milliseconds)
        assertEquals("青空", uiState.await().query)
    }

    @Test
    fun クエリに一致する飲食店ログを取得できる() = runTest {
        insertSampleFoodLogs()

        viewModel.updateQuery("青空")
        val result = viewModel.uiState.first {
            it.query == "青空" && it.foodLogs.size == 1
        }

        assertEquals("カフェ青空", result.foodLogs.first().storeName)
    }

    @Test
    fun クエリに一致する飲食店ログがない場合_空のリストになる() = runTest {
        insertSampleFoodLogs()

        viewModel.updateQuery("ラーメン")
        val result = viewModel.uiState.first {
            it.query == "ラーメン" && it.foodLogs.isEmpty()
        }

        assertTrue(result.foodLogs.isEmpty())
    }

    @Test
    fun クエリをクリアした場合_全ての飲食店ログを取得できる() = runTest {
        insertSampleFoodLogs()

        viewModel.updateQuery("青空")
        viewModel.uiState.first {
            it.query == "青空" && it.foodLogs.size == 1
        }

        viewModel.updateQuery("")
        val result = viewModel.uiState.first {
            it.query.isEmpty() && it.foodLogs.size == 2
        }

        assertEquals("カフェ青空", result.foodLogs[0].storeName)
        assertEquals("喫茶こもれび", result.foodLogs[1].storeName)
    }

    @Test
    fun 全件登録されている場合_全体件数を取得できる() = runTest {
        insertSampleFoodLogs()

        val result = viewModel.uiState.first {
            it.foodLogs.size == 2
        }

        assertEquals(2, result.totalCount)
    }

    @Test
    fun 検索結果がある場合_検索結果件数を取得できる() = runTest {
        insertSampleFoodLogs()

        viewModel.updateQuery("青空")

        val result = viewModel.uiState.first {
            it.query == "青空" && it.foodLogs.size == 1
        }

        assertEquals(1, result.resultCount)
        assertEquals(2, result.totalCount)
    }

    @Test
    fun 検索結果がない場合_検索結果件数が0になる() = runTest {
        insertSampleFoodLogs()

        viewModel.updateQuery("ラーメン")

        val result = viewModel.uiState.first {
            it.query == "ラーメン" && it.foodLogs.isEmpty()
        }

        assertEquals(0, result.resultCount)
        assertEquals(2, result.totalCount)
    }

    @Test
    fun ひらがなで検索した場合_カタカナの店舗名を検索できる() = runTest {
        insertSampleFoodLogs()

        viewModel.updateQuery("かふぇ")

        val result = viewModel.uiState.first {
            it.query == "かふぇ" && it.foodLogs.size == 1
        }

        assertEquals("カフェ青空", result.foodLogs.first().storeName)
    }

    @Test
    fun 前後に空白を含めて検索した場合_店舗名を検索できる() = runTest {
        insertSampleFoodLogs()

        viewModel.updateQuery(" 青空 ")

        val result = viewModel.uiState.first {
            it.query == " 青空 " && it.foodLogs.size == 1
        }

        assertEquals("カフェ青空", result.foodLogs.first().storeName)
    }

    private fun insertSampleFoodLogs() {
        repository.setFoodLogs(
            listOf(
                FoodLog(
                    id = 1,
                    storeName = "カフェ青空",
                    normalizedStoreName = "カフェ青空",
                    visitDate = 1L,
                    rating = 4,
                    memo = ""
                ),
                FoodLog(
                    id = 2,
                    storeName = "喫茶こもれび",
                    normalizedStoreName = "喫茶こもれび",
                    visitDate = 2L,
                    rating = 3,
                    memo = ""
                )
            )
        )
    }
}
