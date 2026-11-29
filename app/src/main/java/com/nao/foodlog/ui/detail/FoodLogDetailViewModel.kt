package com.nao.foodlog.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nao.foodlog.data.repository.FoodLogRepository
import com.nao.foodlog.ui.mapper.toUiModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class FoodLogDetailViewModel(
    private val repository: FoodLogRepository,
    private val foodLogId: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow(FoodLogDetailUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<FoodLogDetailEvent>()
    val events = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.getById(foodLogId).collect { foodLog ->
                _uiState.update {
                    it.copy(
                        foodLog = foodLog?.toUiModel()
                    )
                }
            }
        }
    }

    fun deleteFoodLog() {
        if (uiState.value.isDeleting) return

        updateDeleting(true)

        viewModelScope.launch {
            try {
                val deletedCount = repository.delete(foodLogId)

                if (deletedCount > 0) {
                    _events.emit(FoodLogDetailEvent.Deleted)
                } else {
                    _events.emit(FoodLogDetailEvent.DeleteFailed)
                }
            } catch (e: Exception) {
                if (e is CancellationException) {
                    throw e
                }

                _events.emit(FoodLogDetailEvent.DeleteFailed)
            } finally {
                updateDeleting(false)
            }
        }
    }

    private fun updateDeleting(value: Boolean) {
        _uiState.update {
            it.copy(isDeleting = value)
        }
    }
}
