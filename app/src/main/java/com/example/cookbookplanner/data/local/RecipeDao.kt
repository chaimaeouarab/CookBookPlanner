package com.example.cookbookplanner.data.local

import androidx.room.*
import com.example.cookbookplanner.data.model.Recipe
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {

    // Récupérer toutes les recettes, triées par nom
    @Query("SELECT * FROM recipes ORDER BY name ASC")
    fun getAllRecipes(): Flow<List<Recipe>>

    // Récupérer une seule recette par son id
    @Query("SELECT * FROM recipes WHERE id = :id")
    fun getRecipeById(id: Int): Flow<Recipe?>

    // Rechercher par nom ou ingrédients
    @Query("SELECT * FROM recipes WHERE name LIKE '%' || :keyword || '%' OR ingredients LIKE '%' || :keyword || '%'")
    fun searchRecipes(keyword: String): Flow<List<Recipe>>

    // Récupérer uniquement les favoris
    @Query("SELECT * FROM recipes WHERE isFavorite = 1")
    fun getFavoriteRecipes(): Flow<List<Recipe>>

    // Trier par temps de préparation croissant
    @Query("SELECT * FROM recipes ORDER BY preparationTime ASC")
    fun getRecipesSortedByTimeAsc(): Flow<List<Recipe>>

    // Trier par temps de préparation décroissant
    @Query("SELECT * FROM recipes ORDER BY preparationTime DESC")
    fun getRecipesSortedByTimeDesc(): Flow<List<Recipe>>

    // Compter le total des recettes (pour le dashboard)
    @Query("SELECT COUNT(*) FROM recipes")
    fun getTotalRecipesCount(): Flow<Int>

    // Compter les favoris (pour le dashboard)
    @Query("SELECT COUNT(*) FROM recipes WHERE isFavorite = 1")
    fun getFavoriteRecipesCount(): Flow<Int>

    // Ajouter une recette
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: Recipe)

    // Modifier une recette
    @Update
    suspend fun updateRecipe(recipe: Recipe)

    // Supprimer une recette
    @Delete
    suspend fun deleteRecipe(recipe: Recipe)
}