package com.kampus.ecommerce.ui.login

import com.kampus.ecommerce.data.api.RetrofitClient
import com.kampus.ecommerce.data.repository.ProductRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginPresenter(
    private var view: LoginContract.View?
) : LoginContract.Presenter {

    private val repository = ProductRepository(RetrofitClient.apiService)
    private val job = Job()
    private val scope = CoroutineScope(Dispatchers.Main + job)

    override fun doLogin(username: String, pass: String) {
        if (username.isEmpty() || pass.isEmpty()) {
            view?.onLoginError("Username dan Password tidak boleh kosong!")
            return
        }

        view?.showLoading()

        scope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    repository.login(username, pass)
                }
                if (response.isSuccessful) {
                    val token = response.body()?.accessToken ?: ""
                    view?.hideLoading()
                    view?.onLoginSuccess(token)
                } else {
                    view?.hideLoading()
                    view?.onLoginError("Login gagal: username atau password salah.")
                }
            } catch (e: Exception) {
                view?.hideLoading()
                val errorMessage = if (e.message?.contains("Unable to resolve host") == true) {
                    "Tidak ada koneksi internet. Periksa koneksi Anda."
                } else {
                    "Terjadi kesalahan: ${e.message}"
                }
                view?.onLoginError(errorMessage)
            }
        }
    }

    override fun onDestroy() {
        job.cancel()
        view = null
    }
}
