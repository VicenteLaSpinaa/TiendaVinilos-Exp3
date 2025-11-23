package com.example.tiendavinilos.presenter.admin

import android.util.Log
import com.example.tiendavinilos.data.model.Order
import com.example.tiendavinilos.data.network.RetrofitClient
import com.example.tiendavinilos.data.prefs.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AdminOrderListPresenter(private val view: AdminOrderListView, private val sessionManager: SessionManager) {
    private val api = RetrofitClient.apiService

    fun loadOrders() {
        view.showLoading(true)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d("AdminOrderListPresenter", "loadOrders - token? ${sessionManager.getToken() != null}")
                val response = api.getAllOrders()
                withContext(Dispatchers.Main) {
                    view.showLoading(false)
                    if (response.isSuccessful && response.body() != null) {
                        val orders = response.body()!!
                        Log.d("AdminOrderListPresenter", "loadOrders - ${orders.size} pedidos cargados")

                        orders.firstOrNull()?.let { order ->
                            Log.d("AdminOrderListPresenter", "Primer pedido - ID: ${order.id}")
                            Log.d("AdminOrderListPresenter", "  User expandido: ${order.user != null} (${order.user?.name ?: "N/A"})")
                            Log.d("AdminOrderListPresenter", "  Products expandidos: ${order.products != null} (${order.products?.size ?: 0} items)")
                        }

                        view.showOrders(orders)
                    } else if (response.code() == 401) {
                        Log.e("AdminOrderListPresenter", "loadOrders - Token expirado (401)")
                        view.showError("Sesión expirada. Por favor, inicia sesión nuevamente.")
                        view.onSessionExpired() // Llamar al callback de sesión expirada
                    } else {
                        Log.e("AdminOrderListPresenter", "loadOrders - Error ${response.code()}: ${response.message()}")
                        view.showError("No se pudieron cargar los pedidos")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    view.showLoading(false)
                    Log.e("AdminOrderListPresenter", "loadOrders - Excepción: ${e.message}", e)
                    view.showError("Error: ${e.message ?: "Error desconocido"}")
                }
            }
        }
    }

    fun acceptOrder(orderId: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d("AdminOrderListPresenter", "acceptOrder - Actualizando pedido ID: $orderId a estado 'enviado'")
                val body = mapOf("status" to "enviado")
                val response = api.updateOrderStatusAdmin(orderId, body)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        Log.d("AdminOrderListPresenter", "acceptOrder - ✓ Pedido actualizado exitosamente")
                        view.showSuccess("Pedido #$orderId aceptado y marcado como enviado")
                        loadOrders() // Recargar lista
                    } else {
                        val errorBody = response.errorBody()?.string()
                        Log.e("AdminOrderListPresenter", "acceptOrder - Error ${response.code()}: $errorBody")

                        when (response.code()) {
                            404 -> view.showError("El pedido #$orderId no existe")
                            401 -> {
                                view.showError("Sesión expirada")
                                view.onSessionExpired()
                            }
                            403 -> view.showError("No tienes permisos para actualizar pedidos")
                            else -> view.showError("No se pudo actualizar el pedido (Error ${response.code()})")
                        }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Log.e("AdminOrderListPresenter", "acceptOrder - Excepción: ${e.message}", e)
                    view.showError("Error: ${e.message ?: "Error desconocido"}")
                }
            }
        }
    }

    fun rejectOrder(orderId: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d("AdminOrderListPresenter", "rejectOrder - Actualizando pedido ID: $orderId a estado 'rechazado'")
                val body = mapOf("status" to "rechazado")
                val response = api.updateOrderStatusAdmin(orderId, body)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        Log.d("AdminOrderListPresenter", "rejectOrder - ✓ Pedido actualizado exitosamente")
                        view.showSuccess("Pedido #$orderId rechazado")
                        loadOrders() // Recargar lista
                    } else {
                        val errorBody = response.errorBody()?.string()
                        Log.e("AdminOrderListPresenter", "rejectOrder - Error ${response.code()}: $errorBody")

                        when (response.code()) {
                            404 -> view.showError("El pedido #$orderId no existe")
                            401 -> {
                                view.showError("Sesión expirada")
                                view.onSessionExpired()
                            }
                            403 -> view.showError("No tienes permisos para actualizar pedidos")
                            else -> view.showError("No se pudo actualizar el pedido (Error ${response.code()})")
                        }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Log.e("AdminOrderListPresenter", "rejectOrder - Excepción: ${e.message}", e)
                    view.showError("Error: ${e.message ?: "Error desconocido"}")
                }
            }
        }
    }
}

interface AdminOrderListView {
    fun showLoading(show: Boolean)
    fun showOrders(orders: List<Order>)
    fun showError(message: String)
    fun showSuccess(message: String)
    fun onSessionExpired()
}
