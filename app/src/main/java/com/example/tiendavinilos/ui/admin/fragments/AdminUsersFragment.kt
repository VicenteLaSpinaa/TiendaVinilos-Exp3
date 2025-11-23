package com.example.tiendavinilos.ui.admin.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tiendavinilos.databinding.FragmentAdminUsersBinding
import com.example.tiendavinilos.data.model.User
import com.example.tiendavinilos.ui.adapters.UserAdapter
import com.example.tiendavinilos.ui.admin.AdminCreateUserActivity
import com.example.tiendavinilos.ui.admin.AdminEditUserActivity
import com.example.tiendavinilos.presenter.admin.AdminUserListPresenter
import com.example.tiendavinilos.presenter.admin.AdminUserListView
import com.example.tiendavinilos.data.prefs.SessionManager
import com.example.tiendavinilos.data.network.RetrofitClient

class AdminUsersFragment : Fragment(), AdminUserListView {

    private var _binding: FragmentAdminUsersBinding? = null
    private val binding get() = _binding!!

    private lateinit var presenter: AdminUserListPresenter
    private lateinit var adapter: UserAdapter
    private val allUsers = mutableListOf<User>()
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminUsersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())
        RetrofitClient.setSessionManager(sessionManager)
        presenter = AdminUserListPresenter(this, sessionManager)
        setupRecyclerView()
        setupListeners()

        presenter.loadUsers()
    }

    private fun setupRecyclerView() {
        adapter = UserAdapter(
            onClick = { user ->
                val intent = Intent(requireContext(), AdminEditUserActivity::class.java)
                intent.putExtra(AdminEditUserActivity.EXTRA_USER_ID, user.id)
                startActivity(intent)
            },
            onLongClick = { user ->
                showDeleteConfirmation(user)
            }
        )

        binding.recyclerUsers.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerUsers.adapter = adapter
    }

    private fun setupListeners() {
        binding.fabAdd.setOnClickListener {
            val intent = Intent(requireContext(), AdminCreateUserActivity::class.java)
            startActivity(intent)
        }

        binding.swipeRefresh.setOnRefreshListener {
            presenter.loadUsers()
        }

        binding.searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                filterUsers(query)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterUsers(newText)
                return true
            }
        })
    }

    private fun filterUsers(query: String?) {
        if (query.isNullOrEmpty()) {
            adapter.submitList(allUsers)
        } else {
            val filtered = allUsers.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.email.contains(query, ignoreCase = true)
            }
            adapter.submitList(filtered)
        }
    }

    private fun showDeleteConfirmation(user: User) {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Eliminar Usuario")
            .setMessage("¿Estás seguro de eliminar a ${user.name}?")
            .setPositiveButton("Eliminar") { _, _ ->
                presenter.deleteUser(user.id)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun showUsers(users: List<User>) {
        allUsers.clear()
        allUsers.addAll(users)
        adapter.submitList(users)
        binding.swipeRefresh.isRefreshing = false
    }

    override fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }

    override fun showError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        binding.swipeRefresh.isRefreshing = false
    }

    override fun onSessionExpired() {
        val intent = Intent(requireContext(), com.example.tiendavinilos.ui.auth.LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    override fun onResume() {
        super.onResume()
        presenter.loadUsers()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
