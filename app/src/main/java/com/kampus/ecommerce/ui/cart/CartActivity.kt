package com.kampus.ecommerce.ui.cart

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.kampus.ecommerce.databinding.ActivityCartBinding

class CartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCartBinding
    private val viewModel: CartViewModel by viewModels()
    private lateinit var adapter: CartAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Keranjang Belanja"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupRecyclerView()

        // UI hanya melakukan 'observe' terhadap LiveData di ViewModel
        viewModel.cartItems.observe(this) { items ->
            // Update RecyclerView adapter dengan data terbaru
            adapter.submitList(items)

            if (items.isEmpty()) {
                binding.tvEmptyCart.visibility = View.VISIBLE
                binding.rvCart.visibility = View.GONE
            } else {
                binding.tvEmptyCart.visibility = View.GONE
                binding.rvCart.visibility = View.VISIBLE

                val totalPrice = items.sumOf { it.price * it.quantity }
                binding.tvTotalPrice.text = "Total: $${"%.2f".format(totalPrice)}"
                binding.tvItemCount.text = "${items.size} item(s)"
            }
        }

        binding.btnClearCart.setOnClickListener {
            viewModel.clearCart()
        }
    }

    private fun setupRecyclerView() {
        adapter = CartAdapter { cartItem ->
            viewModel.removeFromCart(cartItem.productId)
        }
        binding.rvCart.layoutManager = LinearLayoutManager(this)
        binding.rvCart.adapter = adapter
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
