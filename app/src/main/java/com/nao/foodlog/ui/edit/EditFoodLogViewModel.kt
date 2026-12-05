package com.nao.foodlog.ui.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nao.foodlog.data.local.entity.FoodLog
import com.nao.foodlog.data.repository.FoodLogRepository
import com.nao.foodlog.ui.mapper.toEditContentState
import kotlinx.coroutines.flow.MutableStateFlow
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
                    updateContentState(EditFoodLogContentState.Error)
                }
                .collect(::updateFoodLogState)
        }
    }

    private fun updateContentState(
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

                // 初回取得時やNotFoundから復帰した場合はDBの値を反映する
                currentContent == null -> foodLog.toEditContentState()

                // 編集中の入力値をDBの再取得によって上書きしない
                else -> currentContent
            }

            currentState.copy(contentState = contentState)
        }
    }
}
