package com.example.tiendavinilos.presenter.auth

import com.example.tiendavinilos.data.network.RetrofitClient
import com.example.tiendavinilos.data.prefs.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterPresenter(
    private val view: RegisterView,
    private val sessionManager: SessionManager
) {
    private val apiService = RetrofitClient.apiService

    fun onRegisterClicked(name: String, email: String, password: String, confirmPassword: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
            view.showError("Por favor, complete todos los campos")
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            view.showError("Ingrese un email válido")
            return
        }
        if (password.length < 6) {
            view.showError("La contraseña debe tener al menos 6 caracteres")
            return
        }
        if (password != confirmPassword) {
            view.showError("Las contraseñas no coinciden")
            return
        }

        view.showLoading(true)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val body = mapOf(
                    "name" to name,
                    "email" to email,
                    "password" to password
                )
                val response = apiService.signup(body)
                withContext(Dispatchers.Main) {
                    view.showLoading(false)
                    if (response.isSuccessful && response.body() != null) {
                        val loginResponse = response.body()!!
                        sessionManager.saveSession(loginResponse)
                        view.navigateToMenu()
                    } else {
                        view.showError("El email ya está registrado")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    view.showLoading(false)
                    view.showError("Error de conexión: ${e.message}")
                }
            }
        }
    }
}
