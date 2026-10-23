package com.nao.foodlog.ui.model

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.nao.foodlog.R

enum class CategoryType(
    @StringRes val labelResId: Int,
    val icon: ImageVector,
    val backgroundColor: Color,
    val contentColor: Color
) {
    CAFE(
        labelResId = R.string.category_cafe,
        icon = Icons.Default.LocalCafe,
        backgroundColor = Color(0xFF794E3C),
        contentColor = Color.White
    ),
    RESTAURANT(
        labelResId = R.string.category_restaurant,
        icon = Icons.Default.RestaurantMenu,
        backgroundColor = Color(0xFFE3B9B0),
        contentColor = Color(0xFF880C3D)
    ),
    OTHER(
        labelResId = R.string.category_other,
        icon = Icons.Default.Storefront,
        backgroundColor = Color(0xFF8C4157),
        contentColor = Color.White
    );

    companion object {
        fun fromName(name: String?) = entries.find { it.name == name }
    }
}
