package com.nao.foodlog.ui.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nao.foodlog.data.repository.FoodLogRepository
import java.time.Clock

class AddFoodLogViewModelFactory(
    private val repository: FoodLogRepository,
    private val clock: Clock = Clock.systemDefaultZone()
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(AddFoodLogViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AddFoodLogViewModel(
                repository = repository,
                clock = clock
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel")
    }
}
