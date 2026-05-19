package com.example.cookbookplanner.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cookbookplanner.data.local.AppDatabase
import com.example.cookbookplanner.data.model.MealPlan
import com.example.cookbookplanner.data.repository.MealPlanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MealPlanViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MealPlanRepository

    private val _mealPlans = MutableStateFlow<List<MealPlan>>(emptyList())
    val mealPlans: StateFlow<List<MealPlan>> = _mealPlans

    init {
        val dao = AppDatabase.getDatabase(application).mealPlanDao()
        repository = MealPlanRepository(dao)
        loadMealPlans()
    }

    fun loadMealPlans() {
        viewModelScope.launch {
            repository.getAllMealPlans().collectLatest {
                _mealPlans.value = it
            }
        }
    }

    fun insertMealPlan(mealPlan: MealPlan) {
        viewModelScope.launch {
            repository.insertMealPlan(mealPlan)
        }
    }

    fun deleteMealPlan(mealPlan: MealPlan) {
        viewModelScope.launch {
            repository.deleteMealPlan(mealPlan)
        }
    }
}