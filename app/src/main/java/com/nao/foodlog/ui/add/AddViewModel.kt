package com.nao.foodlog.ui.add

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class AddViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AddUiState())
    val uiState = _uiState.asStateFlow()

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
}
