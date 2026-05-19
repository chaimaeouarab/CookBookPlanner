package com.example.cookbookplanner.data.repository

import com.example.cookbookplanner.data.local.MealPlanDao
import com.example.cookbookplanner.data.model.MealPlan

class MealPlanRepository(private val mealPlanDao: MealPlanDao) {
    // Récupérer tous les repas planifiés
    fun getAllMealPlans() = mealPlanDao.getAllMealPlans()
    // Compter les repas planifiés (pour le dashboard)
    fun getMealPlansCount() = mealPlanDao.getMealPlansCount()
    // Ajouter un repas planifié
    suspend fun insertMealPlan(mealPlan: MealPlan) = mealPlanDao.insertMealPlan(mealPlan)
    // Supprimer un repas planifié
    suspend fun deleteMealPlan(mealPlan: MealPlan) = mealPlanDao.deleteMealPlan(mealPlan)
}
