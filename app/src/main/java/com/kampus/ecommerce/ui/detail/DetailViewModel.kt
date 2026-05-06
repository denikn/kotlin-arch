package com.kampus.ecommerce.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.kampus.ecommerce.data.api.RetrofitClient
import com.kampus.ecommerce.data.local.AppDatabase
import com.kampus.ecommerce.data.local.CartEntity
import com.kampus.ecommerce.data.model.Product
import com.kampus.ecommerce.data.repository.CartRepository
import com.kampus.ecommerce.data.repository.ProductRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetailViewModel(application: Application) : AndroidViewModel(application) {

    private val productRepository = ProductRepository(RetrofitClient.apiService)
    private val cartRepository: CartRepository

    private val _product = MutableLiveData<Product?>()
    val product: LiveData<Product?> = _product

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _addToCartResult = MutableLiveData<Boolean>()
    val addToCartResult: LiveData<Boolean> = _addToCartResult

    init {
        val cartDao = AppDatabase.getDatabase(application).cartDao()
        cartRepository = CartRepository(cartDao)
    }

    fun loadProduct(productId: Int) {
        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    productRepository.getProductById(productId)
                }
                if (response.isSuccessful) {
                    _product.value = response.body()
                } else {
                    _errorMessage.value = "Gagal memuat detail produk."
                }
            } catch (e: Exception) {
                _errorMessage.value = if (e.message?.contains("Unable to resolve host") == true) {
                    "Tidak ada koneksi internet."
                } else {
                    "Terjadi kesalahan: ${e.message}"
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addToCart(product: Product) {
        viewModelScope.launch(Dispatchers.IO) {
            val cartItem = CartEntity(
                productId = product.id,
                title = product.title,
                price = product.price,
                thumbnail = product.thumbnail,
                quantity = 1
            )
            cartRepository.insertToCart(cartItem)
            withContext(Dispatchers.Main) {
                _addToCartResult.value = true
            }
        }
    }
}
