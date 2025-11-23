package com.example.tiendavinilos.presenter.auth

import com.example.tiendavinilos.data.model.LoginRequest
import com.example.tiendavinilos.data.network.RetrofitClient
import com.example.tiendavinilos.data.prefs.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginPresenter(
    private val view: LoginView,
    private val sessionManager: SessionManager
) {

    private val apiService = RetrofitClient.apiService

    fun onLoginClicked(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            view.showError("Por favor, complete todos los campos")
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            view.showError("Ingrese un email válido")
            return
        }

        view.showLoading(true)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val loginRequest = LoginRequest(email, password)
                val response = apiService.login(loginRequest)

                withContext(Dispatchers.Main) {
                    view.showLoading(false)

                    if (response.isSuccessful && response.body() != null) {
                        val loginResponse = response.body()!!
                        val active = loginResponse.status ?: true
                        if (!active) {
                            view.showError("Su cuenta ha sido bloqueada. Contacte al administrador.")
                            return@withContext
                        }
                        sessionManager.saveSession(loginResponse)
                        view.navigateToMenu()
                    } else {
                        view.showError("Credenciales incorrectas")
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

interface LoginView {
    fun showLoading(show: Boolean)
    fun showError(message: String)
    fun navigateToMenu()
}
