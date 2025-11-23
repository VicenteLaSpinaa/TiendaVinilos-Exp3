package com.example.tiendavinilos.ui.checkout

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.tiendavinilos.R
import com.example.tiendavinilos.data.model.Product
import com.example.tiendavinilos.data.network.RetrofitClient
import com.example.tiendavinilos.data.prefs.SessionManager
import com.example.tiendavinilos.data.repository.OrderRepository
import com.example.tiendavinilos.data.repository.ProductRepository
import com.example.tiendavinilos.presenter.checkout.CheckoutPresenter
import com.example.tiendavinilos.presenter.checkout.CheckoutView
import com.example.tiendavinilos.ui.adapters.CheckoutAdapter
import com.example.tiendavinilos.ui.menu.MenuActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.*

class CheckoutActivity : AppCompatActivity(), CheckoutView {

    private lateinit var toolbar: MaterialToolbar
    private lateinit var rvOrderProducts: RecyclerView
    private lateinit var tvCheckoutTotal: TextView
    private lateinit var btnConfirmOrder: MaterialButton
    private lateinit var loadingOverlay: FrameLayout

    private lateinit var presenter: CheckoutPresenter
    private lateinit var adapter: CheckoutAdapter
    private lateinit var productIds: List<Int>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        productIds = intent.getIntegerArrayListExtra("product_ids") ?: emptyList()
        val total = intent.getDoubleExtra("total", 0.0)

        android.util.Log.d("CheckoutActivity", "════════════════════════════════════════")
        android.util.Log.d("CheckoutActivity", "onCreate - Product IDs: $productIds")
        android.util.Log.d("CheckoutActivity", "onCreate - Total recibido del intent: $total")
        android.util.Log.d("CheckoutActivity", "════════════════════════════════════════")

        initViews()
        setupToolbar()
        setupPresenter()
        setupRecyclerView()
        setupListeners()

        //Mostrar el total recibido del intent inmediatamente si está disponible
        if (total > 0.0) {
            android.util.Log.d("CheckoutActivity", "Mostrando total del intent: $total")
            showTotal(total)
        }

        presenter.loadOrderSummary(productIds)
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        rvOrderProducts = findViewById(R.id.rvOrderProducts)
        tvCheckoutTotal = findViewById(R.id.tvCheckoutTotal)
        btnConfirmOrder = findViewById(R.id.btnConfirmOrder)
        loadingOverlay = findViewById(R.id.loadingOverlay)
    }

    private fun setupToolbar() {
        toolbar.setNavigationIcon(R.drawable.ic_back)
        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupPresenter() {
        val sessionManager = SessionManager(this)
        RetrofitClient.setSessionManager(sessionManager)
        val api = RetrofitClient.apiService
        val orderRepository = OrderRepository(api)
        val productRepository = ProductRepository(api)
        presenter = CheckoutPresenter(this, orderRepository, productRepository, sessionManager)
    }

    private fun setupRecyclerView() {
        adapter = CheckoutAdapter(emptyList())
        rvOrderProducts.layoutManager = LinearLayoutManager(this)
        rvOrderProducts.adapter = adapter
    }

    private fun setupListeners() {
        btnConfirmOrder.setOnClickListener {
            presenter.confirmOrder(productIds)
        }
    }

    override fun showLoading() {
        loadingOverlay.visibility = View.VISIBLE
        btnConfirmOrder.isEnabled = false
    }

    override fun hideLoading() {
        loadingOverlay.visibility = View.GONE
        btnConfirmOrder.isEnabled = true
    }

    override fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun showOrderSuccess(orderId: Int) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.order_created_success))
            .setMessage(getString(R.string.order_number, orderId))
            .setPositiveButton("OK") { _, _ ->
                // Volver al menú principal
                val intent = Intent(this, MenuActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                }
                startActivity(intent)
                finish()
            }
            .setCancelable(false)
            .show()
    }

    override fun showProducts(products: List<Product>) {
        adapter.submitList(products)
    }

    override fun showTotal(total: Double) {
        android.util.Log.d("CheckoutActivity", "════════════════════════════════════════")
        android.util.Log.d("CheckoutActivity", "showTotal - Total recibido: $total")
        val format = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
        format.maximumFractionDigits = 0
        val formatted = format.format(total)
        android.util.Log.d("CheckoutActivity", "showTotal - Total formateado: $formatted")
        android.util.Log.d("CheckoutActivity", "════════════════════════════════════════")
        tvCheckoutTotal.text = formatted
    }
}

