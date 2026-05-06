package com.kampus.ecommerce.ui.detail

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.kampus.ecommerce.databinding.ActivityDetailBinding

class DetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PRODUCT_ID = "extra_product_id"
    }

    private lateinit var binding: ActivityDetailBinding
    private val viewModel: DetailViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val productId = intent.getIntExtra(EXTRA_PRODUCT_ID, -1)
        if (productId == -1) {
            Toast.makeText(this, "Produk tidak ditemukan.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        observeViewModel()
        viewModel.loadProduct(productId)
    }

    private fun observeViewModel() {
        // UI hanya melakukan 'observe' terhadap LiveData di ViewModel
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.contentLayout.visibility = if (isLoading) View.GONE else View.VISIBLE
        }

        viewModel.product.observe(this) { product ->
            product?.let {
                supportActionBar?.title = it.title
                binding.tvDetailTitle.text = it.title
                binding.tvDetailDescription.text = it.description
                binding.tvDetailPrice.text = "$${"%.2f".format(it.price)}"
                binding.tvDetailCategory.text = "Kategori: ${it.category}"
                binding.tvDetailRating.text = "Rating: ★ ${it.rating} | Stok: ${it.stock}"

                Glide.with(this)
                    .load(it.thumbnail)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(binding.ivDetailImage)

                binding.btnAddToCart.setOnClickListener { _ ->
                    viewModel.addToCart(it)
                }
            }
        }

        viewModel.errorMessage.observe(this) { message ->
            message?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
            }
        }

        viewModel.addToCartResult.observe(this) { success ->
            if (success) {
                Toast.makeText(this, "Produk berhasil ditambahkan ke keranjang!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
