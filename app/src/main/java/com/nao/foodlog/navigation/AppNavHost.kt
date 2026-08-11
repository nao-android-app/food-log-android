package com.nao.foodlog.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nao.foodlog.ui.add.AddRoute
import com.nao.foodlog.ui.home.HomeRoute

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(route = Screen.Home.route) {
            HomeRoute(
                onAddClick = {
                    navController.navigate(Screen.Add.route)
                }
            )
        }

        composable(route = Screen.Add.route) {
            AddRoute(
                onSaved = { navController.popBackStack() }
            )
        }
    }
}
