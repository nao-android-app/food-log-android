package com.nao.foodlog.ui.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nao.foodlog.data.repository.FoodLogRepository

class AddViewModelFactory(
    private val repository: FoodLogRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(AddViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AddViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel")
    }
}
