package com.kampus.ecommerce.ui.product

import com.kampus.ecommerce.data.api.RetrofitClient
import com.kampus.ecommerce.data.repository.ProductRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProductPresenter(
    private var view: ProductContract.View?
) : ProductContract.Presenter {

    private val repository = ProductRepository(RetrofitClient.apiService)
    private val job = Job()
    private val scope = CoroutineScope(Dispatchers.Main + job)

    override fun loadProducts() {
        view?.showLoading()

        scope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    repository.getProducts()
                }
                if (response.isSuccessful) {
                    val products = response.body()?.products ?: emptyList()
                    view?.hideLoading()
                    view?.onProductsLoaded(products)
                } else {
                    view?.hideLoading()
                    view?.onError("Gagal memuat produk. Coba lagi.")
                }
            } catch (e: Exception) {
                view?.hideLoading()
                val errorMessage = if (e.message?.contains("Unable to resolve host") == true) {
                    "Tidak ada koneksi internet. Periksa koneksi Anda."
                } else {
                    "Terjadi kesalahan: ${e.message}"
                }
                view?.onError(errorMessage)
            }
        }
    }

    override fun onDestroy() {
        job.cancel()
        view = null
    }
}
