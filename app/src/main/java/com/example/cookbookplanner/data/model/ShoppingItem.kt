package com.example.cookbookplanner.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
//structure pour la liste d'achats.
@Entity(tableName = "shopping_items")
data class ShoppingItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String = "",
    val quantity: String = "",
    val isBought: Boolean = false //le produit est acheté ou non
)