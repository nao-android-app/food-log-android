package com.nao.foodlog.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nao.foodlog.data.repository.FoodLogRepository
import com.nao.foodlog.ui.mapper.toUiModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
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
            repository.getById(foodLogId)
                .catch { e ->
                    if (e is CancellationException) {
                        throw e
                    }

                    updateContentState(FoodLogDetailContentState.Error)
                }
                .collect { foodLog ->
                    _uiState.update { currentState ->
                        val currentContent = currentState.contentState
                                as? FoodLogDetailContentState.Content

                        val contentState = foodLog?.let {
                            FoodLogDetailContentState.Content(
                                foodLog = it.toUiModel(),
                                isDeleting = currentContent?.isDeleting ?: false
                            )
                        } ?: FoodLogDetailContentState.NotFound

                        currentState.copy(contentState = contentState)
                    }
                }
        }
    }

    fun deleteFoodLog() {
        val content = uiState.value.contentState as?
                FoodLogDetailContentState.Content ?: return
        if (content.isDeleting) return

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
        _uiState.update { state ->
            val content = state.contentState as? FoodLogDetailContentState.Content
                ?: return@update state

            state.copy(
                contentState = content.copy(isDeleting = value)
            )
        }
    }

    private fun updateContentState(
        contentState: FoodLogDetailContentState
    ) {
        _uiState.update {
            it.copy(contentState = contentState)
        }
    }
}
