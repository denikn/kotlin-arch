package com.kampus.ecommerce.ui.cart

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.kampus.ecommerce.data.local.AppDatabase
import com.kampus.ecommerce.data.local.CartEntity
import com.kampus.ecommerce.data.repository.CartRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CartViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CartRepository
    val cartItems: LiveData<List<CartEntity>>

    init {
        val cartDao = AppDatabase.getDatabase(application).cartDao()
        repository = CartRepository(cartDao)
        cartItems = repository.allCartItems
    }

    fun addToCart(product: CartEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertToCart(product)
        }
    }

    fun removeFromCart(productId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.removeFromCart(productId)
        }
    }

    fun clearCart() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearCart()
        }
    }
}
