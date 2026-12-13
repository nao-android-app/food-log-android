package com.nao.foodlog.ui.detail

import com.nao.foodlog.testutil.FakeFoodLogRepository
import com.nao.foodlog.testutil.MainDispatcherRule
import com.nao.foodlog.testutil.createFoodLog
import com.nao.foodlog.ui.mapper.toUiModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@Suppress("NonAsciiCharacters")
class FoodLogDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeFoodLogRepository
    private lateinit var viewModel: FoodLogDetailViewModel

    private val foodLogId = 0L

    private fun currentContentState() = viewModel.uiState.value.contentState
            as FoodLogDetailContentState.Content

    @Before
    fun setup() {
        repository = FakeFoodLogRepository()
        repository.setFoodLogs(listOf(createFoodLog()))
        viewModel = FoodLogDetailViewModel(repository, foodLogId)
    }

    @Test
    fun 指定したIDの記録を取得できる() = runTest {
        val result = viewModel.uiState.first {
            it.contentState is FoodLogDetailContentState.Content
        }

        assertEquals(
            FoodLogDetailContentState.Content(
                createFoodLog().toUiModel()
            ),
            result.contentState
        )
    }

    @Test
    fun 指定したIDの記録が存在しない場合_NotFoundになる() = runTest {
        viewModel = FoodLogDetailViewModel(repository, 999L)

        val result = viewModel.uiState.first {
            it.contentState == FoodLogDetailContentState.NotFound
        }

        assertEquals(
            FoodLogDetailContentState.NotFound,
            result.contentState
        )
    }

    @Test
    fun 記録の取得に失敗した場合_Errorになる() = runTest {
        repository.shouldFailOnGetById = true
        viewModel = FoodLogDetailViewModel(repository, foodLogId)

        val result = viewModel.uiState.first {
            it.contentState == FoodLogDetailContentState.Error
        }

        assertEquals(
            FoodLogDetailContentState.Error,
            result.contentState
        )
    }

    @Test
    fun 対象の記録がリポジトリから削除された場合_NotFoundになる() = runTest {
        // 最初の記録が取得されるまで待つ
        viewModel.uiState.first {
            it.contentState is FoodLogDetailContentState.Content
        }

        val result = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.uiState
                .map { it.contentState }
                .drop(1)
                .first {
                    it == FoodLogDetailContentState.NotFound
                }
        }

        repository.delete(foodLogId)

        assertEquals(
            FoodLogDetailContentState.NotFound,
            result.await()
        )
    }

    @Test
    fun 削除に成功した場合_Deletedイベントを送信する() = runTest {
        val event = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.events.first()
        }

        viewModel.deleteFoodLog()

        assertEquals(FoodLogDetailEvent.Deleted, event.await())
    }

    @Test
    fun 削除に失敗した場合_DeleteFailedイベントを送信する() = runTest {
        repository.shouldFailOnDelete = true

        val event = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.events.first()
        }

        viewModel.deleteFoodLog()

        assertEquals(FoodLogDetailEvent.DeleteFailed, event.await())
    }

    @Test
    fun 記録が存在しない場合_削除処理を実行しない() = runTest {
        viewModel = FoodLogDetailViewModel(repository, 999L)

        viewModel.uiState.first {
            it.contentState == FoodLogDetailContentState.NotFound
        }

        viewModel.deleteFoodLog()

        assertEquals(0, repository.deleteCallCount)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun 削除開始時にisDeletingがtrueになる() = runTest {
        repository.deleteGate = CompletableDeferred()

        viewModel.deleteFoodLog()
        runCurrent()

        assertTrue(currentContentState().isDeleting)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun 削除失敗後にisDeletingがfalseに戻る() = runTest {
        repository.shouldFailOnDelete = true
        repository.deleteGate = CompletableDeferred()

        viewModel.deleteFoodLog()
        runCurrent()

        assertTrue(currentContentState().isDeleting)

        repository.deleteGate?.complete(Unit)
        advanceUntilIdle()

        assertFalse(currentContentState().isDeleting)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun 削除成功後にNotFoundになる() = runTest {
        repository.deleteGate = CompletableDeferred()

        viewModel.deleteFoodLog()
        runCurrent()

        assertTrue(currentContentState().isDeleting)

        repository.deleteGate?.complete(Unit)
        advanceUntilIdle()

        assertEquals(
            FoodLogDetailContentState.NotFound,
            viewModel.uiState.value.contentState
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun 削除処理中に再度呼び出しても削除処理が重複しない() = runTest {
        repository.deleteGate = CompletableDeferred()

        viewModel.deleteFoodLog()
        runCurrent()

        viewModel.deleteFoodLog()
        runCurrent()

        assertEquals(1, repository.deleteCallCount)

        repository.deleteGate?.complete(Unit)
        advanceUntilIdle()

        assertEquals(1, repository.deleteCallCount)
    }

    @Test
    fun 記録が更新された場合_最新の内容に更新される() = runTest {
        viewModel.uiState.first {
            it.contentState is FoodLogDetailContentState.Content
        }

        repository.update(
            createFoodLog(
                storeName = "更新後の店舗名"
            )
        )

        val result = viewModel.uiState.first {
            val content = it.contentState as? FoodLogDetailContentState.Content
            content?.foodLog?.storeName == "更新後の店舗名"
        }

        val content = result.contentState as FoodLogDetailContentState.Content

        assertEquals("更新後の店舗名", content.foodLog.storeName)
    }
}
