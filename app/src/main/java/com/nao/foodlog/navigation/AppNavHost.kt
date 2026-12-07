package com.nao.foodlog.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nao.foodlog.ui.add.AddFoodLogRoute
import com.nao.foodlog.ui.detail.FoodLogDetailRoute
import com.nao.foodlog.ui.edit.EditFoodLogRoute
import com.nao.foodlog.ui.home.HomeRoute

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    var homeSnackbarEvent by rememberSaveable {
        mutableStateOf<HomeSnackbarEvent?>(null)
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(route = Screen.Home.route) {
            HomeRoute(
                onAddClick = {
                    navController.navigate(Screen.Add.route)
                },
                onFoodLogClick = { foodLogId ->
                    navController.navigate(
                        Screen.Detail.createRoute(foodLogId)
                    )
                },
                snackbarEvent = homeSnackbarEvent,
                onSnackbarShown = {
                    homeSnackbarEvent = null
                }
            )
        }

        composable(route = Screen.Add.route) {
            AddFoodLogRoute(
                onSaved = {
                    homeSnackbarEvent = HomeSnackbarEvent.Saved
                    navController.popBackStack()
                },
                onBackClick = {
                    navController.popBackStack()
                }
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
            val foodLogUpdated by backStackEntry.savedStateHandle
                .getStateFlow("food_log_updated", false)
                .collectAsStateWithLifecycle()

            FoodLogDetailRoute(
                foodLogId = foodLogId,
                onDeleted = {
                    homeSnackbarEvent = HomeSnackbarEvent.Deleted
                    navController.popBackStack()
                },
                onEditClick = {
                    navController.navigate(
                        Screen.Edit.createRoute(foodLogId)
                    )
                },
                onBackClick = {
                    navController.popBackStack()
                },
                showUpdatedSnackbar = foodLogUpdated,
                onUpdatedSnackbarShown = {
                    backStackEntry.savedStateHandle["food_log_updated"] = false
                }
            )
        }

        composable(
            route = Screen.Edit.route,
            arguments = listOf(
                navArgument("foodLogId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val foodLogId = requireNotNull(
                backStackEntry.arguments?.getLong("foodLogId")
            )

            EditFoodLogRoute(
                foodLogId = foodLogId,
                onUpdated = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("food_log_updated", true)

                    navController.popBackStack()
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
