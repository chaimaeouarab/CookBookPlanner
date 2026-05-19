package com.example.cookbookplanner.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
//faire la relation entre recette et un jour de la semaine et un type de repas
//type : petit-déjeuner, déjeuner,diner.
@Entity(tableName = "meal_plans")
data class MealPlan(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val recipeName: String = "",
    val day: String = "",
    val mealType: String = ""
)
