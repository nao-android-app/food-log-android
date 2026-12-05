package com.nao.foodlog.ui.edit

import com.nao.foodlog.ui.model.CategoryType

sealed interface EditFoodLogContentState {
    data object Loading : EditFoodLogContentState

    data class Content(
        val storeName: String = "",
        val selectedCategory: CategoryType? = null,
        val selectedDate: Long? = null,
        val rating: Int = 0,
        val memo: String = "",
        val showValidationError: Boolean = false,
        val isUpdating: Boolean = false
    ) : EditFoodLogContentState {
        val storeNameError: Boolean
            get() = showValidationError && storeName.isBlank()
    }

    data object NotFound : EditFoodLogContentState

    data object Error : EditFoodLogContentState
}
