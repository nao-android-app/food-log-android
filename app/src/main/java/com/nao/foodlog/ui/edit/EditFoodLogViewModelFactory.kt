package com.nao.foodlog.ui.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nao.foodlog.data.repository.FoodLogRepository

class EditFoodLogViewModelFactory(
    private val repository: FoodLogRepository,
    private val foodLogId: Long
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(EditFoodLogViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EditFoodLogViewModel(
                repository = repository,
                foodLogId = foodLogId
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel")
    }
}
