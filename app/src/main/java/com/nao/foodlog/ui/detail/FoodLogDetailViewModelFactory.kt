package com.nao.foodlog.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nao.foodlog.data.repository.FoodLogRepository

class FoodLogDetailViewModelFactory(
    private val repository: FoodLogRepository,
    private val foodLogId: Long
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(FoodLogDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FoodLogDetailViewModel(
                repository = repository,
                foodLogId = foodLogId
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel")
    }
}
