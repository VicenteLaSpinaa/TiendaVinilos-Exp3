package com.example.tiendavinilos.ui.cart

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.tiendavinilos.R
import com.example.tiendavinilos.data.model.Product
import com.example.tiendavinilos.data.network.RetrofitClient
import com.example.tiendavinilos.data.prefs.SessionManager
import com.example.tiendavinilos.data.repository.ProductRepository
import com.example.tiendavinilos.presenter.cart.CartPresenter
import com.example.tiendavinilos.presenter.cart.CartView
import com.example.tiendavinilos.ui.adapters.CartAdapter
import com.example.tiendavinilos.ui.checkout.CheckoutActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.example.tiendavinilos.utils.PriceFormatter

class CartActivity : AppCompatActivity(), CartView {

    private lateinit var toolbar: MaterialToolbar
    private lateinit var rvCartItems: RecyclerView
    private lateinit var layoutEmptyCart: LinearLayout
    private lateinit var btnContinueShopping: MaterialButton
    private lateinit var cardTotal: MaterialCardView
    private lateinit var tvTotalAmount: TextView
    private lateinit var btnCheckout: MaterialButton
    private lateinit var loadingOverlay: FrameLayout

    private lateinit var presenter: CartPresenter
    private lateinit var adapter: CartAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        initViews()
        setupToolbar()
        setupPresenter()
        setupRecyclerView()
        setupListeners()

        presenter.loadCartProducts()
    }

    override fun onResume() {
        super.onResume()
        //Recargar carrito cuando se regresa a la actividad
        presenter.loadCartProducts()
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        rvCartItems = findViewById(R.id.rvCartItems)
        layoutEmptyCart = findViewById(R.id.layoutEmptyCart)
        btnContinueShopping = findViewById(R.id.btnContinueShopping)
        cardTotal = findViewById(R.id.cardTotal)
        tvTotalAmount = findViewById(R.id.tvTotalAmount)
        btnCheckout = findViewById(R.id.btnCheckout)
        loadingOverlay = findViewById(R.id.loadingOverlay)
    }

    private fun setupToolbar() {
        toolbar.title = getString(R.string.cart_title)
        toolbar.setNavigationIcon(R.drawable.ic_back)
        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupPresenter() {
        val sessionManager = SessionManager(this)
        RetrofitClient.setSessionManager(sessionManager)
        val api = RetrofitClient.apiService
        val repository = ProductRepository(api)
        presenter = CartPresenter(this, repository, sessionManager)
    }

    private fun setupRecyclerView() {
        adapter = CartAdapter(emptyList()) { product ->
            presenter.removeFromCart(product.id)
            Toast.makeText(this, R.string.removed_from_cart, Toast.LENGTH_SHORT).show()
        }
        rvCartItems.layoutManager = LinearLayoutManager(this)
        rvCartItems.adapter = adapter
    }

    private fun setupListeners() {
        btnContinueShopping.setOnClickListener {
            finish()
        }

        btnCheckout.setOnClickListener {
            presenter.proceedToCheckout()
        }
    }

    override fun showLoading() {
        loadingOverlay.visibility = View.VISIBLE
    }

    override fun hideLoading() {
        loadingOverlay.visibility = View.GONE
    }

    override fun showProducts(products: List<Product>) {
        rvCartItems.visibility = View.VISIBLE
        cardTotal.visibility = View.VISIBLE
        layoutEmptyCart.visibility = View.GONE
        adapter.submitList(products)
    }

    override fun showEmptyCart() {
        rvCartItems.visibility = View.GONE
        cardTotal.visibility = View.GONE
        layoutEmptyCart.visibility = View.VISIBLE
    }

    override fun showTotal(total: Double) {
        android.util.Log.d("CartActivity", "showTotal - Total recibido: $total")
        val formattedTotal = PriceFormatter.formatCLP(total)
        android.util.Log.d("CartActivity", "showTotal - Total formateado: $formattedTotal")
        tvTotalAmount.text = formattedTotal
    }

    override fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun navigateToCheckout(productIds: List<Int>, total: Double) {
        val intent = Intent(this, CheckoutActivity::class.java).apply {
            putIntegerArrayListExtra("product_ids", ArrayList(productIds))
            putExtra("total", total)
        }
        startActivity(intent)
        finish()
    }

    override fun updateCartBadge(count: Int) {
    }
}
