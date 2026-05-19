package com.example.cookbookplanner.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class Recipe(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String = "",
    val category: String = "",
    val preparationTime: Int = 0,
    val difficulty: String = "",
    val ingredients: String = "",
    val instructions: String = "",
    val isFavorite: Boolean = false,
    val imageUri: String = "  "  // on garde imageUri mais on stocke le nom du drawable
)
