package com.nao.foodlog.ui.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nao.foodlog.data.local.entity.FoodLog
import com.nao.foodlog.data.repository.FoodLogRepository
import com.nao.foodlog.data.search.normalizeSearchQuery
import com.nao.foodlog.ui.model.CategoryType
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import kotlin.coroutines.cancellation.CancellationException

class AddFoodLogViewModel(
    private val repository: FoodLogRepository,
    // テスト時に日時を設定可能にするため、
    // 現在日時を直接取得する代わりにClockを注入する
    clock: Clock = Clock.systemDefaultZone()
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        AddFoodLogUiState(
            selectedDate = currentDateMillis(clock)
        )
    )
    val uiState = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<AddFoodLogEvent>()
    val events = _events.asSharedFlow()

    private fun currentDateMillis(clock: Clock): Long =
        LocalDate.now(clock)
            .atStartOfDay(clock.zone)
            .toInstant()
            .toEpochMilli()

    fun updateStoreName(value: String) {
        _uiState.update {
            it.copy(storeName = value)
        }
    }

    fun updateVisitDate(value: Long?) {
        _uiState.update {
            it.copy(selectedDate = value)
        }
    }

    fun updateCategory(value: CategoryType?) {
        _uiState.update {
            it.copy(selectedCategory = value)
        }
    }

    fun updateRating(value: Int) {
        _uiState.update {
            it.copy(rating = value)
        }
    }

    fun updateMemo(value: String) {
        _uiState.update {
            it.copy(memo = value)
        }
    }

    private fun updateSaving(value: Boolean) {
        _uiState.update {
            it.copy(isSaving = value)
        }
    }

    fun saveFoodLog() {
        _uiState.update {
            it.copy(showValidationError = true)
        }

        val state = uiState.value
        if (state.storeNameError || state.isSaving) {
            return
        }

        val selectedDate = state.selectedDate ?: return
        updateSaving(true)
        viewModelScope.launch {
            try {
                repository.insert(
                    FoodLog(
                        storeName = state.storeName,
                        normalizedStoreName = normalizeSearchQuery(state.storeName),
                        category = state.selectedCategory?.name,
                        visitDate = selectedDate,
                        rating = state.rating,
                        memo = state.memo
                    )
                )
                _events.emit(AddFoodLogEvent.Saved)
            } catch (e: Exception) {
                if (e is CancellationException) {
                    throw e
                }
                updateSaving(false)
                _events.emit(AddFoodLogEvent.SaveFailed)
            }
        }
    }
}
