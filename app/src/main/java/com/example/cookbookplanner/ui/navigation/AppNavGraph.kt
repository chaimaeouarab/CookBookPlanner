package com.example.cookbookplanner.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.cookbookplanner.ui.screen.AddEditRecipeScreen
import com.example.cookbookplanner.ui.screen.DashboardScreen
import com.example.cookbookplanner.ui.screen.MealPlanScreen
import com.example.cookbookplanner.ui.screen.RecipeDetailScreen
import com.example.cookbookplanner.ui.screen.RecipeListScreen
import com.example.cookbookplanner.ui.screen.ShoppingListScreen

// Les routes de l'application
object Routes {
    const val DASHBOARD = "dashboard"
    const val RECIPE_LIST = "recipe_list"
    const val RECIPE_DETAIL = "recipe_detail/{recipeId}"
    const val ADD_RECIPE = "add_recipe"
    const val EDIT_RECIPE = "edit_recipe/{recipeId}"
    const val MEAL_PLAN = "meal_plan"
    const val SHOPPING_LIST = "shopping_list"

    // Fonctions pour construire les routes avec paramètres
    fun recipeDetail(id: Int) = "recipe_detail/$id"
    fun editRecipe(id: Int) = "edit_recipe/$id"
}
//
@Composable
fun AppNavGraph(navController: NavHostController = rememberNavController()) {
//navHost permet de naviguer entre les différents écrans.

    NavHost(
        navController = navController,
        startDestination = Routes.DASHBOARD
    ) {
        // Écran d'accueil
        composable(Routes.DASHBOARD) {
            DashboardScreen(navController = navController)
        }

        // Liste des recettes
        composable(Routes.RECIPE_LIST) {
            RecipeListScreen(navController = navController)
        }

        // Détail d'une recette
        composable(Routes.RECIPE_DETAIL) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getString("recipeId")?.toIntOrNull() ?: 0
            RecipeDetailScreen(
                navController = navController,
                recipeId = recipeId
            )
        }

        // Ajouter une recette
        composable(Routes.ADD_RECIPE) {
            AddEditRecipeScreen(
                navController = navController,
                recipeId = null
            )
        }

        // Modifier une recette
        composable(Routes.EDIT_RECIPE) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getString("recipeId")?.toIntOrNull() ?: 0
            AddEditRecipeScreen(
                navController = navController,
                recipeId = recipeId
            )
        }

        // Planning des repas
        composable(Routes.MEAL_PLAN) {
            MealPlanScreen(navController = navController)
        }

        // Liste de courses
        composable(Routes.SHOPPING_LIST) {
            ShoppingListScreen(navController = navController)
        }
    }
}