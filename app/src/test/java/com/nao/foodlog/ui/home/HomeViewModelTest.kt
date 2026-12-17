package com.nao.foodlog.ui.home

import com.nao.foodlog.testutil.FakeFoodLogRepository
import com.nao.foodlog.testutil.MainDispatcherRule
import com.nao.foodlog.testutil.createFoodLog
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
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
    fun 初期状態はローディングになる() {
        assertEquals(
            HomeContentState.Loading,
            viewModel.uiState.value.contentState
        )
    }

    @Test
    fun 登録データが存在しない場合_Empty状態になる() = runTest {
        val result = viewModel.uiState.first {
            it.contentState == HomeContentState.Empty
        }

        assertEquals(
            HomeContentState.Empty,
            result.contentState
        )
    }

    @Test
    fun クエリが空の場合_全ての飲食店ログを取得できる() = runTest {
        insertSampleFoodLogs()

        val result = awaitUiState {
            it.query.isEmpty() && it.isContent
        }

        val foodLogs = (result.contentState as HomeContentState.Content).foodLogs
        assertEquals("カフェ青空", foodLogs[0].storeName)
        assertEquals("喫茶こもれび", foodLogs[1].storeName)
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
        runCurrent()

        assertEquals("青空", uiState.await().query)
    }

    @Test
    fun 検索文字列に一致する飲食店ログを取得できる() = runTest {
        insertSampleFoodLogs()

        viewModel.updateQuery("青空")
        val result = awaitUiState {
            it.query == "青空" && it.isContent
        }

        val foodLogs = (result.contentState as HomeContentState.Content).foodLogs
        assertEquals("カフェ青空", foodLogs.first().storeName)
    }

    @Test
    fun クエリに一致する飲食店ログがない場合_検索結果なし状態になる() = runTest {
        insertSampleFoodLogs()

        viewModel.updateQuery("ラーメン")
        val result = awaitUiState {
            it.query == "ラーメン" && it.isNoResult
        }

        assertEquals(HomeContentState.NoResult, result.contentState)
        assertEquals(0, result.resultCount)
    }

    @Test
    fun クエリをクリアした場合_全ての飲食店ログを取得できる() = runTest {
        insertSampleFoodLogs()

        viewModel.updateQuery("青空")
        awaitUiState {
            it.query == "青空" && it.isContent
        }

        viewModel.updateQuery("")
        val result = awaitUiState {
            it.query.isEmpty() && it.isContent
        }

        val foodLogs = (result.contentState as HomeContentState.Content).foodLogs
        assertEquals("カフェ青空", foodLogs[0].storeName)
        assertEquals("喫茶こもれび", foodLogs[1].storeName)
    }

    @Test
    fun 登録データが存在する場合_全体件数を取得できる() = runTest {
        insertSampleFoodLogs()

        val result = awaitUiState {
            it.isContent
        }

        assertEquals(2, result.totalCount)
    }

    @Test
    fun 検索結果がある場合_検索結果件数を取得できる() = runTest {
        insertSampleFoodLogs()

        viewModel.updateQuery("青空")

        val result = awaitUiState {
            it.query == "青空" && it.isContent
        }
        assertEquals(1, result.resultCount)
        assertEquals(2, result.totalCount)
    }

    @Test
    fun 検索結果がない場合_検索結果件数が0になる() = runTest {
        insertSampleFoodLogs()

        viewModel.updateQuery("ラーメン")

        val result = awaitUiState {
            it.query == "ラーメン" && it.isNoResult
        }
        assertEquals(0, result.resultCount)
        assertEquals(2, result.totalCount)
    }

    @Test
    fun ひらがなで検索した場合_カタカナの店舗名を検索できる() = runTest {
        insertSampleFoodLogs()

        viewModel.updateQuery("かふぇ")

        val result = awaitUiState {
            it.query == "かふぇ" && it.isContent
        }
        val foodLogs = (result.contentState as HomeContentState.Content).foodLogs
        assertEquals("カフェ青空", foodLogs.first().storeName)
    }

    @Test
    fun 前後に空白を含めて検索した場合_店舗名を検索できる() = runTest {
        insertSampleFoodLogs()

        viewModel.updateQuery(" 青空 ")

        val result = awaitUiState {
            it.query == " 青空 " && it.isContent
        }
        val foodLogs = (result.contentState as HomeContentState.Content).foodLogs
        assertEquals("カフェ青空", foodLogs.first().storeName)
    }

    @Test
    fun 記録が更新された場合_一覧にも最新の内容が反映される() = runTest {
        repository.setFoodLogs(
            listOf(createFoodLog(id = 1L))
        )

        viewModel.uiState.first {
            it.contentState is HomeContentState.Content
        }

        repository.update(
            createFoodLog(
                id = 1L,
                storeName = "更新後の店舗名"
            )
        )

        val result = viewModel.uiState.first {
            val content = it.contentState as? HomeContentState.Content
            content?.foodLogs?.any { foodLog ->
                foodLog.storeName == "更新後の店舗名"
            } == true
        }

        val content = result.contentState as HomeContentState.Content

        assertEquals("更新後の店舗名", content.foodLogs.first().storeName)
    }

    private fun insertSampleFoodLogs() {
        repository.setFoodLogs(
            listOf(
                createFoodLog(),
                createFoodLog(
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

    private suspend fun awaitUiState(
        predicate: (HomeUiState) -> Boolean
    ): HomeUiState {
        return viewModel.uiState.first {
            it.contentState != HomeContentState.Loading && predicate(it)
        }
    }
}
