package com.example.tiendavinilos.presenter.admin

import com.example.tiendavinilos.data.model.User
import com.example.tiendavinilos.data.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AdminEditUserPresenter(private val view: AdminEditUserView) {
    private val api = RetrofitClient.apiService

    fun loadUser(userId: Int) {
        view.showLoading(true)
        CoroutineScope(Dispatchers.IO).launch {
            try {


                val response = api.getAllUsers()
                withContext(Dispatchers.Main) {
                    view.showLoading(false)
                    if (response.isSuccessful && response.body() != null) {
                        val user = response.body()!!.find { it.id == userId }
                        if (user != null) {
                            view.showUser(user)
                        } else {
                            view.showError("Usuario no encontrado (ID: $userId)")
                        }
                    } else {
                        view.showError("No se pudo cargar el usuario")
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

    fun updateUser(userId: Int, name: String, email: String, password: String, role: Boolean, status: Boolean) {
        if (name.isBlank() || email.isBlank()) {
            view.showError("Nombre y email son obligatorios")
            return
        }

        view.showLoading(true)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                //xano requiere que el campo password siempre este presente
                val body = mapOf(
                    "name" to name,
                    "email" to email,
                    "password" to password,  //siempre incluir aunque este vacio
                    "role" to role,
                    "status" to status
                )


                val response = api.patchUser(userId, body)
                withContext(Dispatchers.Main) {
                    view.showLoading(false)
                    if (response.isSuccessful) {
                        view.finishWithSuccess()
                    } else {
                        view.showError("No se pudo actualizar el usuario")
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

    fun deleteUser(userId: Int) {
        view.showLoading(true)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = api.deleteUser(userId)
                withContext(Dispatchers.Main) {
                    view.showLoading(false)
                    if (response.isSuccessful) {
                        view.showError("Usuario eliminado exitosamente")
                        view.finishWithSuccess()
                    } else {
                        view.showError("No se pudo eliminar el usuario")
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

interface AdminEditUserView {
    fun showLoading(show: Boolean)
    fun showError(message: String)
    fun showUser(user: User)
    fun finishWithSuccess()
}

