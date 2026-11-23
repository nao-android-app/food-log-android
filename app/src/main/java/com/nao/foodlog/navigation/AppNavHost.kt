package com.nao.foodlog.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nao.foodlog.ui.add.AddFoodLogRoute
import com.nao.foodlog.ui.detail.FoodLogDetailRoute
import com.nao.foodlog.ui.home.HomeRoute

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    var showSavedSnackbar by rememberSaveable { mutableStateOf(false) }

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(route = Screen.Home.route) {
            HomeRoute(
                onAddClick = {
                    navController.navigate(Screen.Add.route)
                },
                showSavedSnackbar = showSavedSnackbar,
                onSnackbarShown = {
                    showSavedSnackbar = false
                }
            )
        }

        composable(route = Screen.Add.route) {
            AddFoodLogRoute(
                onSaved = {
                    showSavedSnackbar = true
                    navController.popBackStack()
                },
                onBackClick = {
                    navController.popBackStack()
                },
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument("foodLogId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val foodLogId = requireNotNull(
                backStackEntry.arguments?.getLong("foodLogId")
            )

            FoodLogDetailRoute(
                foodLogId = foodLogId,
                onDeleted = {
                    showSavedSnackbar = true
                    navController.popBackStack()
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
