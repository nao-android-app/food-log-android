package com.nao.foodlog.navigation

sealed class Screen(
    val route: String
) {
    data object Home : Screen("home")
    data object Add : Screen("add")
    data object Detail : Screen("detail/{foodLogId}") {
        fun createRoute(foodLogId: Long) = "detail/$foodLogId"
    }

    data object Edit : Screen("edit/{foodLogId}") {
        fun createRoute(foodLogId: Long) = "edit/$foodLogId"
    }
}
