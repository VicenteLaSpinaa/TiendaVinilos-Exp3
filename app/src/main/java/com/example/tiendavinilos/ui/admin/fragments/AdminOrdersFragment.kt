package com.example.tiendavinilos.ui.admin.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tiendavinilos.databinding.FragmentAdminOrdersBinding
import com.example.tiendavinilos.data.model.Order
import com.example.tiendavinilos.ui.adapters.OrderAdapter
import com.example.tiendavinilos.presenter.admin.AdminOrderListPresenter
import com.example.tiendavinilos.presenter.admin.AdminOrderListView
import com.example.tiendavinilos.data.prefs.SessionManager
import com.example.tiendavinilos.data.network.RetrofitClient

class AdminOrdersFragment : Fragment(), AdminOrderListView {

    private var _binding: FragmentAdminOrdersBinding? = null
    private val binding get() = _binding!!

    private lateinit var presenter: AdminOrderListPresenter
    private lateinit var adapter: OrderAdapter
    private val allOrders = mutableListOf<Order>()
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminOrdersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())
        RetrofitClient.setSessionManager(sessionManager)
        presenter = AdminOrderListPresenter(this, sessionManager)
        setupRecyclerView()
        setupListeners()

        presenter.loadOrders()
    }

    private fun setupRecyclerView() {
        adapter = OrderAdapter(
            onAccept = { order ->
                showAcceptConfirmation(order)
            },
            onReject = { order ->
                showRejectConfirmation(order)
            },
            onClick = { order ->
                Toast.makeText(requireContext(), "Pedido #${order.id}", Toast.LENGTH_SHORT).show()
            }
        )

        binding.recyclerOrders.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerOrders.adapter = adapter
    }

    private fun setupListeners() {
        binding.swipeRefresh.setOnRefreshListener {
            presenter.loadOrders()
        }

        binding.searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                filterOrders(query)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterOrders(newText)
                return true
            }
        })
    }

    private fun filterOrders(query: String?) {
        if (query.isNullOrEmpty()) {
            adapter.submitList(allOrders)
        } else {
            val filtered = allOrders.filter {
                it.id.toString().contains(query) ||
                it.userId.toString().contains(query) ||
                it.status.contains(query, ignoreCase = true)
            }
            adapter.submitList(filtered)
        }
    }

    private fun showAcceptConfirmation(order: Order) {
        val message = buildString {
            append("¿Aceptar pedido #${order.id} y marcarlo como enviado?\n\n")
            append("Usuario ID: ${order.userId}\n")
            append("Estado actual: ${order.status}\n")
            append("Productos: ${order.productIds.size} item(s)")
        }

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Aceptar Pedido")
            .setMessage(message)
            .setPositiveButton("Aceptar") { _, _ ->
                presenter.acceptOrder(order.id)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showRejectConfirmation(order: Order) {
        val message = buildString {
            append("¿Rechazar pedido #${order.id}?\n\n")
            append("Usuario ID: ${order.userId}\n")
            append("Estado actual: ${order.status}\n")
            append("Productos: ${order.productIds.size} item(s)")
        }

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Rechazar Pedido")
            .setMessage(message)
            .setPositiveButton("Rechazar") { _, _ ->
                presenter.rejectOrder(order.id)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun showOrders(orders: List<Order>) {
        allOrders.clear()
        allOrders.addAll(orders)
        adapter.submitList(orders)
        binding.swipeRefresh.isRefreshing = false

        if (orders.isEmpty()) {
            binding.emptyState.visibility = View.VISIBLE
            binding.recyclerOrders.visibility = View.GONE
        } else {
            binding.emptyState.visibility = View.GONE
            binding.recyclerOrders.visibility = View.VISIBLE
        }
    }

    override fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }

    override fun showError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        binding.swipeRefresh.isRefreshing = false
    }

    override fun showSuccess(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onSessionExpired() {
        val intent = Intent(requireContext(), com.example.tiendavinilos.ui.auth.LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    override fun onResume() {
        super.onResume()
        presenter.loadOrders()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
