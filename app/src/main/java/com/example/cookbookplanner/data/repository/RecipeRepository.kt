package com.example.cookbookplanner.data.repository

import com.example.cookbookplanner.data.local.RecipeDao
import com.example.cookbookplanner.data.model.Recipe

// Le Repository fait le lien entre ViewModel et DAO
class RecipeRepository(private val recipeDao: RecipeDao) {
    // Récupérer toutes les recettes
    fun getAllRecipes() = recipeDao.getAllRecipes()
    // Récupérer une seule recette par son id
    fun getRecipeById(id: Int) = recipeDao.getRecipeById(id)
    // Rechercher par nom ou ingrédients
    fun searchRecipes(keyword: String) = recipeDao.searchRecipes(keyword)
    // Récupérer uniquement les favoris
    fun getFavoriteRecipes() = recipeDao.getFavoriteRecipes()
    // Trier par temps de préparation croissant
    fun getRecipesSortedByTimeAsc() = recipeDao.getRecipesSortedByTimeAsc()
    // Trier par temps de préparation décroissant
    fun getRecipesSortedByTimeDesc() = recipeDao.getRecipesSortedByTimeDesc()
    // Compter le total des recettes (pour le dashboard)
    fun getTotalRecipesCount() = recipeDao.getTotalRecipesCount()
    // Compter les favoris (pour le dashboard)
    fun getFavoriteRecipesCount() = recipeDao.getFavoriteRecipesCount()
    // Ajouter une recette
    suspend fun insertRecipe(recipe: Recipe) = recipeDao.insertRecipe(recipe)
    // Modifier une recette
    suspend fun updateRecipe(recipe: Recipe) = recipeDao.updateRecipe(recipe)
    // Supprimer une recette
    suspend fun deleteRecipe(recipe: Recipe) = recipeDao.deleteRecipe(recipe)
}