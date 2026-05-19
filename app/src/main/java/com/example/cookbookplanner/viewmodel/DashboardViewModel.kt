package com.example.cookbookplanner.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cookbookplanner.data.local.AppDatabase
import com.example.cookbookplanner.data.repository.MealPlanRepository
import com.example.cookbookplanner.data.repository.RecipeRepository
import com.example.cookbookplanner.data.repository.ShoppingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val recipeRepository: RecipeRepository
    private val mealPlanRepository: MealPlanRepository
    private val shoppingRepository: ShoppingRepository

    // Les 4 statistiques du dashboard
    private val _totalRecipes = MutableStateFlow(0)
    val totalRecipes: StateFlow<Int> = _totalRecipes

    private val _favoriteRecipes = MutableStateFlow(0)
    val favoriteRecipes: StateFlow<Int> = _favoriteRecipes

    private val _totalMealPlans = MutableStateFlow(0)
    val totalMealPlans: StateFlow<Int> = _totalMealPlans

    private val _unboughtItems = MutableStateFlow(0)
    val unboughtItems: StateFlow<Int> = _unboughtItems

    init {
        val db = AppDatabase.getDatabase(application)
        recipeRepository = RecipeRepository(db.recipeDao())
        mealPlanRepository = MealPlanRepository(db.mealPlanDao())
        shoppingRepository = ShoppingRepository(db.shoppingDao())
        loadStats()
    }

    fun loadStats() {
        viewModelScope.launch {
            recipeRepository.getTotalRecipesCount().collectLatest {
                _totalRecipes.value = it
            }
        }
        viewModelScope.launch {
            recipeRepository.getFavoriteRecipesCount().collectLatest {
                _favoriteRecipes.value = it
            }
        }
        viewModelScope.launch {
            mealPlanRepository.getMealPlansCount().collectLatest {
                _totalMealPlans.value = it
            }
        }
        viewModelScope.launch {
            shoppingRepository.getUnboughtItemsCount().collectLatest {
                _unboughtItems.value = it
            }
        }
    }
}