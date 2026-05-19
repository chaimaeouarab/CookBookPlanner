package com.example.cookbookplanner.data.local

import androidx.room.*
import com.example.cookbookplanner.data.model.MealPlan
import kotlinx.coroutines.flow.Flow

@Dao
interface MealPlanDao {

    // Récupérer tous les repas planifiés
    @Query("SELECT * FROM meal_plans ORDER BY day ASC")
    fun getAllMealPlans(): Flow<List<MealPlan>>

    // Compter les repas planifiés (pour le dashboard)
    @Query("SELECT COUNT(*) FROM meal_plans")
    fun getMealPlansCount(): Flow<Int>

    // Ajouter un repas planifié
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealPlan(mealPlan: MealPlan)

    // Supprimer un repas planifié
    @Delete
    suspend fun deleteMealPlan(mealPlan: MealPlan)
}