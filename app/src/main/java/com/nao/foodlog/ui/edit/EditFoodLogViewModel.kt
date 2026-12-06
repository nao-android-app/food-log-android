package com.nao.foodlog.ui.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nao.foodlog.data.local.entity.FoodLog
import com.nao.foodlog.data.repository.FoodLogRepository
import com.nao.foodlog.data.search.normalizeSearchQuery
import com.nao.foodlog.ui.mapper.toEditContentState
import com.nao.foodlog.ui.model.CategoryType
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class EditFoodLogViewModel(
    private val repository: FoodLogRepository,
    private val foodLogId: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditFoodLogUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<EditFoodLogEvent>()
    val events = _events.asSharedFlow()

    init {
        loadFoodLog()
    }

    private fun loadFoodLog() {
        viewModelScope.launch {
            repository.getById(foodLogId)
                .catch { e ->
                    if (e is CancellationException) {
                        throw e
                    }
                    setContentState(EditFoodLogContentState.Error)
                }
                .collect(::updateFoodLogState)
        }
    }

    private fun setContentState(
        contentState: EditFoodLogContentState
    ) {
        _uiState.update {
            it.copy(contentState = contentState)
        }
    }

    private fun updateFoodLogState(foodLog: FoodLog?) {
        _uiState.update { currentState ->
            val currentContent =
                currentState.contentState as? EditFoodLogContentState.Content

            val contentState = when {
                // 記録が削除されている場合はNotFoundにする
                foodLog == null -> EditFoodLogContentState.NotFound

                // 初回取得時やNotFound・Errorから復帰した場合はDBの値を反映する
                currentContent == null -> foodLog.toEditContentState()

                // 編集中の入力値をDBの再取得によって上書きしない
                else -> currentContent
            }

            currentState.copy(contentState = contentState)
        }
    }

    fun saveChanges() {
        val contentState = uiState.value.contentState as?
                EditFoodLogContentState.Content ?: return
        if (contentState.isUpdating) return
        // 店舗名のバリデーション
        if (contentState.storeName.isBlank()) {
            updateContent { copy(showValidationError = true) }
            return
        }

        val selectedDate = contentState.selectedDate ?: return
        val foodLog = FoodLog(
            id = foodLogId,
            storeName = contentState.storeName,
            normalizedStoreName = normalizeSearchQuery(contentState.storeName),
            category = contentState.selectedCategory?.name,
            visitDate = selectedDate,
            rating = contentState.rating,
            memo = contentState.memo
        )

        setUpdating(true)

        viewModelScope.launch {
            try {
                val updatedCount = repository.update(foodLog)

                if (updatedCount > 0) {
                    _events.emit(EditFoodLogEvent.Updated)
                } else {
                    _events.emit(EditFoodLogEvent.UpdateFailed)
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e

                _events.emit(EditFoodLogEvent.UpdateFailed)
            } finally {
                setUpdating(false)
            }
        }
    }

    private fun setUpdating(value: Boolean) {
        updateContent { copy(isUpdating = value) }
    }

    fun onStoreNameChanged(value: String) {
        updateContent { copy(storeName = value) }
    }

    fun onCategorySelected(value: CategoryType?) {
        updateContent { copy(selectedCategory = value) }
    }

    fun onVisitDateChanged(value: Long?) {
        updateContent { copy(selectedDate = value) }
    }

    fun onRatingChanged(value: Int) {
        updateContent { copy(rating = value) }
    }

    fun onMemoChanged(value: String) {
        updateContent { copy(memo = value) }
    }

    private fun updateContent(
        transform: EditFoodLogContentState.Content.() ->
        EditFoodLogContentState.Content
    ) {
        _uiState.update { currentState ->
            val contentState =
                currentState.contentState as? EditFoodLogContentState.Content
                    ?: return@update currentState

            currentState.copy(
                contentState = contentState.transform()
            )
        }
    }
}
