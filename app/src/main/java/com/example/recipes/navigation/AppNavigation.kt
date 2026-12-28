package com.example.recipes.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.recipes.presentation.add_recipe.AddRecipeScreen
import com.example.recipes.presentation.cooking.CookingScreen
import com.example.recipes.presentation.detail.RecipeDetailScreen
import com.example.recipes.presentation.home.HomeScreen
import com.example.recipes.presentation.settings.SettingsScreen
import com.example.recipes.presentation.shopping.ShoppingListScreen

/**
 * Destinations for the application.
 */
sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object AddRecipe : Screen("add_recipe")
    data object EditRecipe : Screen("edit_recipe/{recipeId}") {
        const val ARG_RECIPE_ID = "recipeId"
        fun createRoute(recipeId: Long): String = "edit_recipe/$recipeId"
    }
    data object RecipeDetail : Screen("recipe_detail/{recipeId}") {
        const val ARG_RECIPE_ID = "recipeId"
        fun createRoute(recipeId: Long): String = "recipe_detail/$recipeId"
    }
    data object Cooking : Screen("cooking/{recipeId}/{servings}") {
        const val ARG_RECIPE_ID = "recipeId"
        const val ARG_SERVINGS = "servings"
        fun createRoute(recipeId: Long, servings: Int): String = "cooking/$recipeId/$servings"
    }
    data object Shopping : Screen("shopping")
    data object Settings : Screen("settings")
}

/**
 * Main application navigation graph.
 */

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    // A second quick tap must not close the screen below
    fun navigateBack(from: Screen) {
        if (navController.currentDestination?.route == from.route)
            navController.popBackStack()
    }

    fun navigateFromBottomBar(screen: Screen) {
        navController.navigate(screen.route) {
            popUpTo(Screen.Home.route)
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(route = Screen.Home.route) {
            HomeScreen(
                onRecipeClick = { recipeId ->
                    navController.navigate(Screen.RecipeDetail.createRoute(recipeId))
                },
                onAddRecipeClick = {
                    navController.navigate(Screen.AddRecipe.route)
                },
                onShoppingClick = { navigateFromBottomBar(Screen.Shopping) },
                onSettingsClick = { navigateFromBottomBar(Screen.Settings) }
            )
        }

        composable(route = Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navigateBack(from = Screen.Settings) },
                onShoppingClick = { navigateFromBottomBar(Screen.Shopping) }
            )
        }

        composable(route = Screen.Shopping.route) {
            ShoppingListScreen(
                onNavigateBack = { navigateBack(from = Screen.Shopping) },
                onRecipesClick = {
                    navController.popBackStack(Screen.Home.route, inclusive = false)
                },
                onSettingsClick = { navigateFromBottomBar(Screen.Settings) }
            )
        }

        composable(route = Screen.AddRecipe.route) {
            AddRecipeScreen(
                onNavigateBack = { navigateBack(from = Screen.AddRecipe) }
            )
        }

        composable(
            route = Screen.EditRecipe.route,
            arguments = listOf(
                navArgument(Screen.EditRecipe.ARG_RECIPE_ID) {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getLong(Screen.EditRecipe.ARG_RECIPE_ID) ?: 0L
            AddRecipeScreen(
                recipeId = recipeId,
                onNavigateBack = { navigateBack(from = Screen.EditRecipe) },
                onRecipeDeleted = {
                    navController.popBackStack(Screen.Home.route, inclusive = false)
                }
            )
        }

        composable(
            route = Screen.RecipeDetail.route,
            arguments = listOf(
                navArgument(Screen.RecipeDetail.ARG_RECIPE_ID) {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getLong(Screen.RecipeDetail.ARG_RECIPE_ID) ?: 0L
            RecipeDetailScreen(
                recipeId = recipeId,
                onNavigateBack = { navigateBack(from = Screen.RecipeDetail) },
                onEditRecipe = {
                    navController.navigate(Screen.EditRecipe.createRoute(recipeId))
                },
                onStartCooking = { servings ->
                    navController.navigate(Screen.Cooking.createRoute(recipeId, servings)) {
                        launchSingleTop = true
                    }
                },
                onOpenShoppingList = {
                    navController.navigate(Screen.Shopping.route) { launchSingleTop = true }
                }
            )
        }

        composable(
            route = Screen.Cooking.route,
            arguments = listOf(
                navArgument(Screen.Cooking.ARG_RECIPE_ID) { type = NavType.LongType },
                navArgument(Screen.Cooking.ARG_SERVINGS) { type = NavType.IntType }
            )
        ) { backStackEntry ->
            CookingScreen(
                recipeId = backStackEntry.arguments?.getLong(Screen.Cooking.ARG_RECIPE_ID) ?: 0L,
                servings = backStackEntry.arguments?.getInt(Screen.Cooking.ARG_SERVINGS) ?: 1,
                onFinish = { navigateBack(from = Screen.Cooking) }
            )
        }
    }
}
