package com.example.cookbookplanner.data.repository

import com.example.cookbookplanner.data.local.ShoppingDao
import com.example.cookbookplanner.data.model.ShoppingItem

class ShoppingRepository(private val shoppingDao: ShoppingDao) {
    // Récupérer tous les articles
    fun getAllItems() = shoppingDao.getAllItems()
    // Compter les articles non achetés (pour le dashboard)
    fun getUnboughtItemsCount() = shoppingDao.getUnboughtItemsCount()
    // Ajouter un article
    suspend fun insertItem(item: ShoppingItem) = shoppingDao.insertItem(item)
    // Modifier un article (pour marquer comme acheté)
    suspend fun updateItem(item: ShoppingItem) = shoppingDao.updateItem(item)
    // Supprimer un article
    suspend fun deleteItem(item: ShoppingItem) = shoppingDao.deleteItem(item)
}