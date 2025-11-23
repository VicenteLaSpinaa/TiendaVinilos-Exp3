package com.example.tiendavinilos.ui.menu

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.GridLayoutManager
import com.example.tiendavinilos.R
import com.example.tiendavinilos.data.network.RetrofitClient
import com.example.tiendavinilos.data.prefs.SessionManager
import com.example.tiendavinilos.databinding.ActivityMenuBinding
import com.example.tiendavinilos.presenter.menu.MenuPresenter
import com.example.tiendavinilos.presenter.menu.MenuView
import com.example.tiendavinilos.ui.adapters.ProductAdapter
import com.example.tiendavinilos.ui.auth.LoginActivity
import com.example.tiendavinilos.ui.product.CreateProductActivity
import com.example.tiendavinilos.ui.product.DetailActivity
import com.example.tiendavinilos.ui.product.EditProductActivity
import com.example.tiendavinilos.ui.profile.ProfileActivity

class MenuActivity : AppCompatActivity(), MenuView {

    private lateinit var binding: ActivityMenuBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var presenter: MenuPresenter
    private lateinit var adapter: ProductAdapter
    private var isAdmin: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        RetrofitClient.setSessionManager(sessionManager)
        presenter = MenuPresenter(this, sessionManager)

        isAdmin = sessionManager.getRole()

        setupToolbar()
        setupList()
        setupSearchAndRefresh()
        setupFab()

        presenter.loadUserGreeting()
        presenter.loadProducts()
    }

    private fun setupToolbar() {
        val toolbar = binding.topAppBar
        toolbar.title = getString(R.string.menu_title)

        //Mostrar Panel de Admin solo para admins
        val adminMenuItem = toolbar.menu.findItem(R.id.action_admin_panel)
        adminMenuItem?.isVisible = isAdmin

        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_cart -> {
                    startActivity(Intent(this, com.example.tiendavinilos.ui.cart.CartActivity::class.java))
                    true
                }
                R.id.action_admin_panel -> {
                    startActivity(Intent(this, com.example.tiendavinilos.ui.admin.AdminPanelActivity::class.java))
                    true
                }
                R.id.action_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                R.id.action_logout -> {
                    logout()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupList() {
        adapter = ProductAdapter(
            emptyList(),
            onClick = { product ->
                if (isAdmin) {
                    val intent = Intent(this, EditProductActivity::class.java)
                    intent.putExtra(EditProductActivity.EXTRA_PRODUCT_ID, product.id)
                    startActivityForResult(intent, 2001)
                } else {
                    val intent = Intent(this, DetailActivity::class.java)
                    intent.putExtra(DetailActivity.EXTRA_PRODUCT_ID, product.id)
                    startActivity(intent)
                }
            },
            onLongClick = { product ->
                if (isAdmin) confirmDelete(product.id)
            }
        )
        binding.recyclerProducts.layoutManager = GridLayoutManager(this, 2) // Cambio a 2 columnas
        binding.recyclerProducts.adapter = adapter
    }

    private fun setupSearchAndRefresh() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                presenter.onSearchQuery(query)
                return true
            }
            override fun onQueryTextChange(newText: String?): Boolean {
                presenter.onSearchQuery(newText)
                return true
            }
        })

        //SwipeRefreshLayout para refrescar manualmente con colores naranja
        binding.swipeRefresh.setColorSchemeResources(
            R.color.orange_primary,
            R.color.orange_accent,
            R.color.orange_primary_dark
        )
        binding.swipeRefresh.setOnRefreshListener {
            presenter.loadProducts()
        }
    }

    private fun setupFab() {
        binding.fabAdd.visibility = if (isAdmin) android.view.View.VISIBLE else android.view.View.GONE
        binding.fabAdd.setOnClickListener {
            startActivityForResult(Intent(this, CreateProductActivity::class.java), 2000)
        }
    }

    private fun confirmDelete(productId: Int) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.title_delete_product))
            .setMessage(getString(R.string.msg_delete_product_confirm))
            .setPositiveButton(getString(R.string.action_delete)) { _, _ -> presenter.deleteProduct(productId) }
            .setNegativeButton(getString(R.string.action_cancel), null)
            .show()
    }

    // MenuView implementation
    override fun showWelcomeName(name: String) {
        binding.topAppBar.title = "Hola, $name"
    }

    override fun showProducts(products: List<com.example.tiendavinilos.data.model.Product>) {
        adapter.submitList(products)
    }

    override fun showProductsLoading(show: Boolean) {
        binding.progressBarProducts.visibility = if (show) android.view.View.VISIBLE else android.view.View.GONE
        binding.swipeRefresh.isRefreshing = show
    }

    override fun showError(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_LONG).show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if ((requestCode == 2000 || requestCode == 2001) && resultCode == RESULT_OK) {
            android.util.Log.d("MenuActivity", "onActivityResult - Recargando productos")
            presenter.loadProducts()
        }
    }

    // No recargar automáticamente en onResume para evitar múltiples llamadas
    // Solo recargar cuando sea necesario (después de crear/editar)

    private fun logout() {
        sessionManager.logout()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
