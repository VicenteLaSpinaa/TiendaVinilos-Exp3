package com.example.tiendavinilos.ui.profile

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.tiendavinilos.data.network.RetrofitClient
import com.example.tiendavinilos.data.prefs.SessionManager
import com.example.tiendavinilos.databinding.ActivityProfileBinding

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        RetrofitClient.setSessionManager(sessionManager)

        loadProfile()

        binding.btnBack.setOnClickListener { finish() }
    }

    private fun loadProfile() {
        // Primero intentamos de la API para tener datos actualizados si falla usamos SessionManager
        val localName = sessionManager.getUserName()
        val localEmail = sessionManager.getUserEmail()
        val role = if (sessionManager.getRole()) "Admin" else "Cliente"
        val status = if (sessionManager.getStatus()) "Activo" else "Bloqueado"

        binding.tvName.text = localName ?: "—"
        binding.tvEmail.text = localEmail ?: "—"
        binding.tvRole.text = role
        binding.tvStatus.text = status

    }
}

