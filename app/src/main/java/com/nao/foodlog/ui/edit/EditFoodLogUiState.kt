package com.nao.foodlog.ui.edit

import com.nao.foodlog.ui.model.CategoryType

data class EditFoodLogUiState(
    val storeName: String = "",
    val selectedCategory: CategoryType? = null,
    val selectedDate: Long? = null,
    val rating: Int = 0,
    val memo: String = "",
    val showValidationError: Boolean = false,
    val isUpdating: Boolean = false
) {
    val storeNameError: Boolean
        get() = showValidationError && storeName.isBlank()
}

