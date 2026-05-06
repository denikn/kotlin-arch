package com.kampus.ecommerce.ui.product

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.kampus.ecommerce.data.model.Product
import com.kampus.ecommerce.databinding.ActivityProductListBinding
import com.kampus.ecommerce.ui.cart.CartActivity
import com.kampus.ecommerce.ui.detail.DetailActivity

class ProductListActivity : AppCompatActivity(), ProductContract.View {

    private lateinit var binding: ActivityProductListBinding
    private lateinit var presenter: ProductPresenter
    private lateinit var adapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Daftar Produk"

        setupRecyclerView()

        presenter = ProductPresenter(this)
        presenter.loadProducts()

        binding.fabCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter { product ->
            val intent = Intent(this, DetailActivity::class.java).apply {
                putExtra(DetailActivity.EXTRA_PRODUCT_ID, product.id)
            }
            startActivity(intent)
        }
        binding.rvProducts.layoutManager = LinearLayoutManager(this)
        binding.rvProducts.adapter = adapter
    }

    override fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.rvProducts.visibility = View.GONE
    }

    override fun hideLoading() {
        binding.progressBar.visibility = View.GONE
        binding.rvProducts.visibility = View.VISIBLE
    }

    override fun onProductsLoaded(products: List<Product>) {
        adapter.submitList(products)
    }

    override fun onError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        presenter.onDestroy()
    }
}
