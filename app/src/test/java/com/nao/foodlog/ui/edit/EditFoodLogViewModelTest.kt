package com.nao.foodlog.ui.edit

import com.nao.foodlog.testutil.FakeFoodLogRepository
import com.nao.foodlog.testutil.MainDispatcherRule
import com.nao.foodlog.testutil.createFoodLog
import com.nao.foodlog.ui.model.CategoryType
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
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
class EditFoodLogViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeFoodLogRepository
    private lateinit var viewModel: EditFoodLogViewModel

    private val foodLogId = 0L

    private fun currentContentState() =
        viewModel.uiState.value.contentState as EditFoodLogContentState.Content

    @Before
    fun setup() {
        repository = FakeFoodLogRepository()
        repository.setFoodLogs(listOf(createFoodLog()))
        viewModel = EditFoodLogViewModel(repository, foodLogId)
    }

    @Test
    fun 指定したIDの記録を取得して初期値に反映する() = runTest {
        val result = viewModel.uiState.first {
            it.contentState is EditFoodLogContentState.Content
        }

        val content = result.contentState as EditFoodLogContentState.Content

        assertEquals("カフェ青空", content.storeName)
        assertEquals(CategoryType.CAFE, content.selectedCategory)
        assertEquals(1L, content.selectedDate)
        assertEquals(4, content.rating)
        assertEquals("テラス席からの眺めが良かった", content.memo)
    }

    @Test
    fun 指定したIDの記録が存在しない場合_NotFoundになる() = runTest {
        viewModel = EditFoodLogViewModel(repository, 999L)

        val result = viewModel.uiState.first {
            it.contentState == EditFoodLogContentState.NotFound
        }

        assertEquals(
            EditFoodLogContentState.NotFound,
            result.contentState
        )
    }

    @Test
    fun 対象の記録が削除された場合_NotFoundになる() = runTest {
        awaitContentState()

        repository.delete(foodLogId)

        val result = viewModel.uiState.first {
            it.contentState == EditFoodLogContentState.NotFound
        }

        assertEquals(
            EditFoodLogContentState.NotFound,
            result.contentState
        )
    }

    @Test
    fun 記録の取得に失敗した場合_Errorになる() = runTest {
        repository.shouldFailOnGetById = true
        viewModel = EditFoodLogViewModel(repository, foodLogId)

        val result = viewModel.uiState.first {
            it.contentState == EditFoodLogContentState.Error
        }

        assertEquals(
            EditFoodLogContentState.Error,
            result.contentState
        )
    }

    @Test
    fun 入力値を変更するとUiStateに反映される() = runTest {
        awaitContentState()

        viewModel.onStoreNameChanged("新しい店舗")
        viewModel.onCategorySelected(CategoryType.RESTAURANT)
        viewModel.onVisitDateChanged(100L)
        viewModel.onRatingChanged(5)
        viewModel.onMemoChanged("更新後のメモ")

        val content = currentContentState()

        assertEquals("新しい店舗", content.storeName)
        assertEquals(CategoryType.RESTAURANT, content.selectedCategory)
        assertEquals(100L, content.selectedDate)
        assertEquals(5, content.rating)
        assertEquals("更新後のメモ", content.memo)
    }

    @Test
    fun 店舗名が空の場合_更新せずバリデーションエラーを表示する() = runTest {
        awaitContentState()

        viewModel.onStoreNameChanged(" ")
        viewModel.saveChanges()

        assertTrue(currentContentState().storeNameError)
        assertEquals(0, repository.updateCallCount)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun 更新中はisUpdatingがtrueになる() = runTest {
        awaitContentState()
        repository.updateGate = CompletableDeferred()

        viewModel.saveChanges()
        runCurrent()

        assertTrue(currentContentState().isUpdating)

        repository.updateGate?.complete(Unit)
        advanceUntilIdle()

        assertFalse(currentContentState().isUpdating)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun 更新中に再度呼び出しても更新処理が重複しない() = runTest {
        awaitContentState()
        repository.updateGate = CompletableDeferred()

        viewModel.saveChanges()
        runCurrent()
        viewModel.saveChanges()
        runCurrent()

        assertEquals(1, repository.updateCallCount)

        repository.updateGate?.complete(Unit)
        advanceUntilIdle()

        assertEquals(1, repository.updateCallCount)
    }

    @Test
    fun 更新に成功した場合_Updatedイベントを送信する() = runTest {
        awaitContentState()

        viewModel.onStoreNameChanged(" かふぇ青空 ")
        viewModel.onCategorySelected(CategoryType.RESTAURANT)
        viewModel.onVisitDateChanged(100L)
        viewModel.onRatingChanged(5)
        viewModel.onMemoChanged("更新後のメモ")

        val event = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.events.first()
        }

        viewModel.saveChanges()

        assertEquals(EditFoodLogEvent.Updated, event.await())

        val updated = repository.getFoodLogs().single()

        assertEquals(foodLogId, updated.id)
        assertEquals(" かふぇ青空 ", updated.storeName)
        assertEquals("カフェ青空", updated.normalizedStoreName)
        assertEquals("RESTAURANT", updated.category)
        assertEquals(100L, updated.visitDate)
        assertEquals(5, updated.rating)
        assertEquals("更新後のメモ", updated.memo)
    }

    @Test
    fun 更新に失敗した場合_UpdateFailedイベントを送信する() = runTest {
        awaitContentState()
        repository.shouldFailOnUpdate = true
        val event = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.events.first()
        }

        viewModel.saveChanges()

        assertEquals(EditFoodLogEvent.UpdateFailed, event.await())
        assertFalse(currentContentState().isUpdating)
    }

    private suspend fun awaitContentState() {
        viewModel.uiState.first {
            it.contentState is EditFoodLogContentState.Content
        }
    }
}
