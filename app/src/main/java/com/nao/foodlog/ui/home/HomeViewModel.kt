package com.nao.foodlog.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nao.foodlog.data.repository.FoodLogRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    repository: FoodLogRepository
) : ViewModel() {
    val uiState = repository
        .getAll()
        .map { foodLogs ->
            HomeUiState(
                foodLogs = foodLogs.map { it.toUiModel() }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState()
        )
}
