package com.example.tiendavinilos.ui.admin

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.tiendavinilos.data.network.RetrofitClient
import com.example.tiendavinilos.data.prefs.SessionManager
import com.example.tiendavinilos.databinding.ActivityAdminCreateUserBinding
import com.example.tiendavinilos.presenter.admin.AdminCreateUserPresenter
import com.example.tiendavinilos.presenter.admin.AdminCreateUserView

class AdminCreateUserActivity : AppCompatActivity(), AdminCreateUserView {

    private lateinit var binding: ActivityAdminCreateUserBinding
    private lateinit var presenter: AdminCreateUserPresenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminCreateUserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val session = SessionManager(this)
        if (!session.getRole()) {
            Toast.makeText(this, "Acceso denegado", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        RetrofitClient.setSessionManager(session)
        presenter = AdminCreateUserPresenter(this)

        setupToolbar()
        setupButtons()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupButtons() {
        binding.btnCreate.setOnClickListener {
            val name = binding.etName.text.toString()
            val email = binding.etEmail.text.toString()
            val password = binding.etPassword.text.toString()
            val role = binding.switchRole.isChecked
            val status = binding.switchStatus.isChecked

            presenter.createUser(name, email, password, role, status)
        }

        binding.btnCancel.setOnClickListener {
            finish()
        }
    }

    override fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnCreate.isEnabled = !show
    }

    override fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun finishWithSuccess() {
        Toast.makeText(this, "Usuario creado exitosamente", Toast.LENGTH_SHORT).show()
        setResult(RESULT_OK)
        finish()
    }
}

