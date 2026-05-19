package com.example.cookbookplanner.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cookbookplanner.data.local.AppDatabase
import com.example.cookbookplanner.data.model.ShoppingItem
import com.example.cookbookplanner.data.repository.ShoppingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ShoppingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ShoppingRepository

    private val _items = MutableStateFlow<List<ShoppingItem>>(emptyList())
    val items: StateFlow<List<ShoppingItem>> = _items

    init {
        val dao = AppDatabase.getDatabase(application).shoppingDao()
        repository = ShoppingRepository(dao)
        loadItems()
    }

    fun loadItems() {
        viewModelScope.launch {
            repository.getAllItems().collectLatest {
                _items.value = it
            }
        }
    }

    fun insertItem(item: ShoppingItem) {
        viewModelScope.launch {
            repository.insertItem(item)
        }
    }

    fun toggleBought(item: ShoppingItem) {
        viewModelScope.launch {
            repository.updateItem(item.copy(isBought = !item.isBought))
        }
    }

    fun deleteItem(item: ShoppingItem) {
        viewModelScope.launch {
            repository.deleteItem(item)
        }
    }
}