package com.example.tiendavinilos.presenter.admin

import android.util.Log
import com.example.tiendavinilos.data.model.User
import com.example.tiendavinilos.data.network.RetrofitClient
import com.example.tiendavinilos.data.prefs.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AdminUserListPresenter(private val view: AdminUserListView, private val sessionManager: SessionManager) {
    private val api = RetrofitClient.apiService

    fun loadUsers() {
        view.showLoading(true)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val token = sessionManager.getToken()
                Log.d("AdminUserListPresenter", "loadUsers - token? ${token != null}")
                val response = api.getAllUsers()
                withContext(Dispatchers.Main) {
                    view.showLoading(false)
                    if (response.isSuccessful && response.body() != null) {
                        Log.d("AdminUserListPresenter", "loadUsers - ${response.body()!!.size} usuarios cargados")
                        view.showUsers(response.body()!!)
                    } else if (response.code() == 401) {
                        Log.e("AdminUserListPresenter", "loadUsers - Token expirado (401)")
                        view.showError("Sesión expirada. Por favor, inicia sesión nuevamente.")
                        view.onSessionExpired()
                    } else {
                        val errorBody = response.errorBody()?.string()
                        Log.e("AdminUserListPresenter", "════════════════════════════════════════")
                        Log.e("AdminUserListPresenter", "loadUsers - Error ${response.code()}: ${response.message()}")
                        Log.e("AdminUserListPresenter", "Error Body: $errorBody")
                        Log.e("AdminUserListPresenter", "════════════════════════════════════════")

                        //mensaje especifico segun el error
                        val errorMsg = when (response.code()) {
                            500 -> "Error del servidor. Verifica la configuración del endpoint /users en Xano"
                            403 -> "No tienes permisos de administrador. Verifica la precondición (current_user.role == true)"
                            404 -> "El endpoint /users no existe en Xano"
                            401 -> "Token de autenticación expirado o inválido"
                            else -> "No se pudieron cargar los usuarios (Error ${response.code()})"
                        }
                        view.showError(errorMsg)
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    view.showLoading(false)
                    Log.e("AdminUserListPresenter", "loadUsers - Excepción: ${e.message}", e)
                    view.showError("Error: ${e.message ?: "Error desconocido"}")
                }
            }
        }
    }

    fun deleteUser(userId: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = api.deleteUser(userId)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        view.showError("Usuario eliminado exitosamente")
                        loadUsers() // Recargar lista
                    } else {
                        view.showError("No se pudo eliminar el usuario")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    view.showError("Error: ${e.message ?: "Error desconocido"}")
                }
            }
        }
    }
}

interface AdminUserListView {
    fun showLoading(show: Boolean)
    fun showUsers(users: List<User>)
    fun showError(message: String)
    fun onSessionExpired()
}
