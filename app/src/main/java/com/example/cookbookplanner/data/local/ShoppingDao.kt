package com.example.cookbookplanner.data.local

import androidx.room.*
import com.example.cookbookplanner.data.model.ShoppingItem
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingDao {

    // Récupérer tous les articles
    @Query("SELECT * FROM shopping_items ORDER BY isBought ASC")
    fun getAllItems(): Flow<List<ShoppingItem>>

    // Compter les articles non achetés (pour le dashboard)
    @Query("SELECT COUNT(*) FROM shopping_items WHERE isBought = 0")
    fun getUnboughtItemsCount(): Flow<Int>

    // Ajouter un article
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ShoppingItem)

    // Modifier un article (pour marquer comme acheté)
    @Update
    suspend fun updateItem(item: ShoppingItem)

    // Supprimer un article
    @Delete
    suspend fun deleteItem(item: ShoppingItem)
}