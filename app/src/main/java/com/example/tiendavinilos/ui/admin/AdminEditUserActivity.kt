package com.example.tiendavinilos.ui.admin

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.tiendavinilos.data.model.User
import com.example.tiendavinilos.data.network.RetrofitClient
import com.example.tiendavinilos.data.prefs.SessionManager
import com.example.tiendavinilos.databinding.ActivityAdminEditUserBinding
import com.example.tiendavinilos.presenter.admin.AdminEditUserPresenter
import com.example.tiendavinilos.presenter.admin.AdminEditUserView

class AdminEditUserActivity : AppCompatActivity(), AdminEditUserView {

    companion object {
        const val EXTRA_USER_ID = "extra_user_id"
    }

    private lateinit var binding: ActivityAdminEditUserBinding
    private lateinit var presenter: AdminEditUserPresenter
    private var userId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminEditUserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val session = SessionManager(this)
        if (!session.getRole()) {
            Toast.makeText(this, "Acceso denegado", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        RetrofitClient.setSessionManager(session)
        presenter = AdminEditUserPresenter(this)

        userId = intent.getIntExtra(EXTRA_USER_ID, -1)
        if (userId == -1) {
            Toast.makeText(this, "Usuario inválido", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        setupToolbar()
        setupButtons()

        presenter.loadUser(userId)
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupButtons() {
        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString()
            val email = binding.etEmail.text.toString()
            val password = binding.etPassword.text.toString()
            val role = binding.switchRole.isChecked
            val status = binding.switchStatus.isChecked

            presenter.updateUser(userId, name, email, password, role, status)
        }

        binding.btnDelete.setOnClickListener {
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Eliminar Usuario")
                .setMessage("¿Estás seguro de eliminar este usuario?")
                .setPositiveButton("Eliminar") { _, _ ->
                    presenter.deleteUser(userId)
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

        binding.btnCancel.setOnClickListener {
            finish()
        }
    }

    override fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnSave.isEnabled = !show
        binding.btnDelete.isEnabled = !show
    }

    override fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun showUser(user: User) {
        binding.etName.setText(user.name)
        binding.etEmail.setText(user.email)
        binding.switchRole.isChecked = user.role
        binding.switchStatus.isChecked = user.status
    }

    override fun finishWithSuccess() {
        Toast.makeText(this, "Usuario actualizado exitosamente", Toast.LENGTH_SHORT).show()
        setResult(RESULT_OK)
        finish()
    }
}

