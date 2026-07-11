package com.example.foodlog.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.foodlog.ui.add.AddScreen
import com.example.foodlog.ui.home.HomeScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(
            route = Screen.Home.route
        ) {
            HomeScreen(
                onAddClick = {
                    navController.navigate(
                        Screen.Add.route
                    )
                }
            )
        }

        composable(
            route = Screen.Add.route
        ) {
            AddScreen()
        }
    }
}
