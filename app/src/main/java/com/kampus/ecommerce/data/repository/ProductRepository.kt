package com.kampus.ecommerce.data.repository

import com.kampus.ecommerce.data.api.ApiService
import com.kampus.ecommerce.data.model.LoginRequest
import com.kampus.ecommerce.data.model.LoginResponse
import com.kampus.ecommerce.data.model.Product
import com.kampus.ecommerce.data.model.ProductResponse
import retrofit2.Response

class ProductRepository(private val apiService: ApiService) {

    suspend fun login(username: String, password: String): Response<LoginResponse> {
        return apiService.login(LoginRequest(username = username, password = password))
    }

    suspend fun getProducts(): Response<ProductResponse> {
        return apiService.getProducts()
    }

    suspend fun getProductById(id: Int): Response<Product> {
        return apiService.getProductById(id)
    }
}
