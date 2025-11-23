package com.example.tiendavinilos.presenter.admin

import com.example.tiendavinilos.data.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AdminCreateUserPresenter(private val view: AdminCreateUserView) {
    private val api = RetrofitClient.apiService

    fun createUser(name: String, email: String, password: String, role: Boolean, status: Boolean) {

        if (name.isBlank()) {
            view.showError("El nombre es obligatorio")
            return
        }
        if (email.isBlank()) {
            view.showError("El email es obligatorio")
            return
        }
        if (password.isBlank()) {
            view.showError("La contraseña es obligatoria")
            return
        }
        if (password.length < 6) {
            view.showError("La contraseña debe tener al menos 6 caracteres")
            return
        }

        view.showLoading(true)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val body = mapOf(
                    "name" to name,
                    "email" to email,
                    "password" to password,
                    "role" to role,
                    "status" to status
                )

                val response = api.createUser(body)
                withContext(Dispatchers.Main) {
                    view.showLoading(false)
                    if (response.isSuccessful && response.body() != null) {
                        view.finishWithSuccess()
                    } else {
                        val errorMsg = try {
                            response.errorBody()?.string() ?: "No se pudo crear el usuario"
                        } catch (_: Exception) {
                            "No se pudo crear el usuario"
                        }
                        view.showError(errorMsg)
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    view.showLoading(false)
                    view.showError("Error: ${e.message ?: "Error desconocido"}")
                }
            }
        }
    }
}

interface AdminCreateUserView {
    fun showLoading(show: Boolean)
    fun showError(message: String)
    fun finishWithSuccess()
}

