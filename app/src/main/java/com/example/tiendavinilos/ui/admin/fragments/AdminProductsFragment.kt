package com.example.tiendavinilos.ui.admin.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.tiendavinilos.databinding.FragmentAdminProductsBinding
import com.example.tiendavinilos.data.model.Product
import com.example.tiendavinilos.ui.adapters.ProductAdapter
import com.example.tiendavinilos.ui.product.CreateProductActivity
import com.example.tiendavinilos.ui.product.EditProductActivity
import com.example.tiendavinilos.presenter.menu.MenuPresenter
import com.example.tiendavinilos.presenter.menu.MenuView
import com.example.tiendavinilos.data.prefs.SessionManager

class AdminProductsFragment : Fragment(), MenuView {

    private var _binding: FragmentAdminProductsBinding? = null
    private val binding get() = _binding!!

    private lateinit var presenter: MenuPresenter
    private lateinit var adapter: ProductAdapter
    private val allProducts = mutableListOf<Product>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminProductsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        presenter = MenuPresenter(this, SessionManager(requireContext()))
        setupRecyclerView()
        setupListeners()

        presenter.loadProducts()
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter(
            emptyList(),
            onClick = { product ->
                val intent = Intent(requireContext(), EditProductActivity::class.java)
                intent.putExtra(EditProductActivity.EXTRA_PRODUCT_ID, product.id)
                startActivity(intent)
            },
            onLongClick = { product ->
                showDeleteConfirmation(product)
            }
        )

        binding.recyclerProducts.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.recyclerProducts.adapter = adapter
    }

    private fun setupListeners() {
        binding.fabAdd.setOnClickListener {
            val intent = Intent(requireContext(), CreateProductActivity::class.java)
            startActivity(intent)
        }

        // Swipe to refresh
        binding.swipeRefresh.setOnRefreshListener {
            presenter.loadProducts()
        }

        // Search
        binding.searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                filterProducts(query)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterProducts(newText)
                return true
            }
        })
    }

    private fun filterProducts(query: String?) {
        if (query.isNullOrEmpty()) {
            adapter.submitList(allProducts)
        } else {
            val filtered = allProducts.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.artist.contains(query, ignoreCase = true) ||
                it.genre.contains(query, ignoreCase = true)
            }
            adapter.submitList(filtered)
        }
    }

    private fun showDeleteConfirmation(product: Product) {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(getString(com.example.tiendavinilos.R.string.title_delete_product))
            .setMessage(getString(com.example.tiendavinilos.R.string.msg_delete_product_confirm))
            .setPositiveButton(getString(com.example.tiendavinilos.R.string.action_delete)) { _, _ ->
                presenter.deleteProduct(product.id)
            }
            .setNegativeButton(getString(com.example.tiendavinilos.R.string.action_cancel), null)
            .show()
    }

    override fun showWelcomeName(name: String) {}

    override fun showProducts(products: List<Product>) {
        allProducts.clear()
        allProducts.addAll(products)
        adapter.submitList(products)
        binding.swipeRefresh.isRefreshing = false
    }

    override fun showProductsLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }

    override fun showError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        binding.swipeRefresh.isRefreshing = false
    }

    override fun onResume() {
        super.onResume()
        presenter.loadProducts()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
