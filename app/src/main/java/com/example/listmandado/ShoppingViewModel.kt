package com.example.listmandado

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel

data class ShoppingItem(
    val id: Int,
    val name: String,
    val quantity: String = "",
    val isSelectedForPurchase: Boolean = false,
    val isBought: Boolean = false
)

class ShoppingViewModel : ViewModel() {
    private var nextId = 1
    private val _items = mutableStateListOf<ShoppingItem>()
    val items: List<ShoppingItem> = _items

    fun addItem(name: String, quantity: String = "") {
        if (name.isNotBlank()) {
            // Al agregar un artículo, se marca automáticamente como seleccionado para la compra
            _items.add(ShoppingItem(
                id = nextId++, 
                name = name, 
                quantity = quantity, 
                isSelectedForPurchase = true
            ))
        }
    }

    fun removeItem(item: ShoppingItem) {
        _items.remove(item)
    }

    fun toggleSelection(item: ShoppingItem) {
        val index = _items.indexOf(item)
        if (index != -1) {
            _items[index] = _items[index].copy(isSelectedForPurchase = !item.isSelectedForPurchase)
        }
    }

    fun toggleBought(item: ShoppingItem) {
        val index = _items.indexOf(item)
        if (index != -1) {
            _items[index] = _items[index].copy(isBought = !item.isBought)
        }
    }

    fun getSelectedItems(): List<ShoppingItem> {
        return _items.filter { it.isSelectedForPurchase }
    }
}
