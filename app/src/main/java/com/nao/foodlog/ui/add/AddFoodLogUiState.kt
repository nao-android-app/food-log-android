package com.nao.foodlog.ui.add

import com.nao.foodlog.ui.model.CategoryType

data class AddFoodLogUiState(
    val storeName: String = "",
    val selectedCategory: CategoryType? = null,
    val selectedDate: Long? = null,
    val rating: Int = 0,
    val memo: String = "",
    val showValidationError: Boolean = false,
    val isSaving: Boolean = false
) {
    val storeNameError: Boolean
        get() = showValidationError && storeName.isBlank()
}
