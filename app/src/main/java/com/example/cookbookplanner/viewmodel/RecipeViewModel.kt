package com.example.cookbookplanner.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cookbookplanner.data.local.AppDatabase
import com.example.cookbookplanner.data.model.Recipe
import com.example.cookbookplanner.data.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class RecipeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RecipeRepository

    // Liste des recettes affichées à l'écran
    private val _recipes = MutableStateFlow<List<Recipe>>(emptyList())
    val recipes: StateFlow<List<Recipe>> = _recipes

    // Recette sélectionnée pour le détail
    private val _selectedRecipe = MutableStateFlow<Recipe?>(null)
    val selectedRecipe: StateFlow<Recipe?> = _selectedRecipe

    init {
        val dao = AppDatabase.getDatabase(application).recipeDao()
        repository = RecipeRepository(dao)
        // Charger toutes les recettes au démarrage
        loadAllRecipes()
    }

    fun loadAllRecipes() {
        viewModelScope.launch {
            repository.getAllRecipes().collectLatest {
                _recipes.value = it
            }
        }
    }

    fun searchRecipes(keyword: String) {
        viewModelScope.launch {
            repository.searchRecipes(keyword).collectLatest {
                _recipes.value = it
            }
        }
    }

    fun loadFavorites() {
        viewModelScope.launch {
            repository.getFavoriteRecipes().collectLatest {
                _recipes.value = it
            }
        }
    }

    fun sortByTimeAsc() {
        viewModelScope.launch {
            repository.getRecipesSortedByTimeAsc().collectLatest {
                _recipes.value = it
            }
        }
    }

    fun sortByTimeDesc() {
        viewModelScope.launch {
            repository.getRecipesSortedByTimeDesc().collectLatest {
                _recipes.value = it
            }
        }
    }

    fun loadRecipeById(id: Int) {
        viewModelScope.launch {
            repository.getRecipeById(id).collectLatest {
                _selectedRecipe.value = it
            }
        }
    }

    fun insertRecipe(recipe: Recipe) {
        viewModelScope.launch {
            repository.insertRecipe(recipe)
        }
    }

    fun updateRecipe(recipe: Recipe) {
        viewModelScope.launch {
            repository.updateRecipe(recipe)
        }
    }

    fun deleteRecipe(recipe: Recipe) {
        viewModelScope.launch {
            repository.deleteRecipe(recipe)
        }
    }

    fun toggleFavorite(recipe: Recipe) {
        viewModelScope.launch {
            repository.updateRecipe(recipe.copy(isFavorite = !recipe.isFavorite))
        }
    }
}