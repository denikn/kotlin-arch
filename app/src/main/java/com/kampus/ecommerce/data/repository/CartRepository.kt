package com.kampus.ecommerce.data.repository

import androidx.lifecycle.LiveData
import com.kampus.ecommerce.data.local.CartDao
import com.kampus.ecommerce.data.local.CartEntity

class CartRepository(private val cartDao: CartDao) {

    // Single Source of Truth dari Database Lokal
    val allCartItems: LiveData<List<CartEntity>> = cartDao.getAllCartItems()

    suspend fun insertToCart(item: CartEntity) {
        cartDao.insert(item)
    }

    suspend fun removeFromCart(productId: Int) {
        cartDao.deleteById(productId)
    }

    suspend fun clearCart() {
        cartDao.deleteAll()
    }
}
