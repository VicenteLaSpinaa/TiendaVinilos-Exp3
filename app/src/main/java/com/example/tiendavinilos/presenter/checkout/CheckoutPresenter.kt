package com.example.tiendavinilos.presenter.checkout

import com.example.tiendavinilos.data.model.Product
import com.example.tiendavinilos.data.prefs.SessionManager
import com.example.tiendavinilos.data.repository.OrderRepository
import com.example.tiendavinilos.data.repository.ProductRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CheckoutPresenter(
    private val view: CheckoutView,
    private val orderRepository: OrderRepository,
    private val productRepository: ProductRepository,
    private val sessionManager: SessionManager
) {

    fun loadOrderSummary(productIds: List<Int>) {
        android.util.Log.d("CheckoutPresenter", "════════════════════════════════════════")
        android.util.Log.d("CheckoutPresenter", "loadOrderSummary - Product IDs: $productIds")
        view.showLoading()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val products = mutableListOf<Product>()
                for (id in productIds) {
                    android.util.Log.d("CheckoutPresenter", "Obteniendo producto ID: $id")
                    val response = productRepository.getProductById(id)
                    if (response.isSuccessful && response.body() != null) {
                        val product = response.body()!!
                        products.add(product)
                        android.util.Log.d("CheckoutPresenter", "  ✓ Producto: ${product.name} - Precio: ${product.price}")
                    } else {
                        android.util.Log.w("CheckoutPresenter", "  ✗ No se pudo obtener producto ID: $id")
                    }
                }

                android.util.Log.d("CheckoutPresenter", "════════════════════════════════════════")
                android.util.Log.d("CheckoutPresenter", "CALCULANDO TOTAL DEL PEDIDO:")

                if (products.isEmpty()) {
                    android.util.Log.e("CheckoutPresenter", "⚠️ ADVERTENCIA: No se cargaron productos!")
                }

                products.forEachIndexed { index, product ->
                    android.util.Log.d("CheckoutPresenter", "  ${index + 1}. ${product.name} = ${product.price}")
                    if (product.price <= 0.0) {
                        android.util.Log.w("CheckoutPresenter", "  ⚠️ ADVERTENCIA: Producto '${product.name}' tiene precio 0 o negativo!")
                    }
                }

                val total = products.sumOf { it.price }
                android.util.Log.d("CheckoutPresenter", "TOTAL CALCULADO: $total")

                if (total <= 0.0) {
                    android.util.Log.e("CheckoutPresenter", "⚠️ ERROR: El total es 0 o negativo!")
                    android.util.Log.e("CheckoutPresenter", "   Posibles causas:")
                    android.util.Log.e("CheckoutPresenter", "   1. Los productos no tienen precio en Xano")
                    android.util.Log.e("CheckoutPresenter", "   2. Los productos no se cargaron correctamente")
                    android.util.Log.e("CheckoutPresenter", "   3. El campo 'price' es null o 0 en la base de datos")
                }
                android.util.Log.d("CheckoutPresenter", "════════════════════════════════════════")

                withContext(Dispatchers.Main) {
                    view.hideLoading()
                    view.showProducts(products)
                    view.showTotal(total)

                    if (total <= 0.0 && products.isNotEmpty()) {
                        view.showError("⚠️ Advertencia: Los productos no tienen precio. Verifica la base de datos.")
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("CheckoutPresenter", "Error en loadOrderSummary: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    view.hideLoading()
                    view.showError("Error al cargar resumen: ${e.message}")
                }
            }
        }
    }

    fun confirmOrder(productIds: List<Int>) {
        android.util.Log.d("CheckoutPresenter", "============ CONFIRMANDO PEDIDO ============")
        android.util.Log.d("CheckoutPresenter", "Product IDs: $productIds")
        android.util.Log.d("CheckoutPresenter", "User ID: ${sessionManager.getUserId()}")

        if (productIds.isEmpty()) {
            view.showError("No hay productos en el pedido")
            return
        }

        view.showLoading()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                android.util.Log.d("CheckoutPresenter", "Llamando API createOrder...")
                val response = orderRepository.createOrder(productIds)

                android.util.Log.d("CheckoutPresenter", "Respuesta recibida - Código: ${response.code()}")
                android.util.Log.d("CheckoutPresenter", "Mensaje: ${response.message()}")

                if (!response.isSuccessful) {
                    val errorBody = response.errorBody()?.string()
                    android.util.Log.e("CheckoutPresenter", "Error Body: $errorBody")
                }

                withContext(Dispatchers.Main) {
                    view.hideLoading()
                    if (response.isSuccessful && response.body() != null) {
                        val order = response.body()!!
                        android.util.Log.d("CheckoutPresenter", "✓ Pedido creado exitosamente - Order ID: ${order.id}")

                        // Limpiar el carrito despues de crear el pedido
                        val cleared = sessionManager.clearCart()
                        android.util.Log.d("CheckoutPresenter", "Carrito limpiado: $cleared")

                        view.showOrderSuccess(order.id)
                    } else {
                        val errorMsg = when (response.code()) {
                            400 -> "Datos inválidos. Verifica los productos."
                            401 -> "No estás autorizado. Inicia sesión nuevamente."
                            404 -> "El endpoint /orders no existe en el servidor. Necesitas crearlo en Xano."
                            429 -> "Demasiadas solicitudes. Espera un momento e intenta de nuevo."
                            500 -> "Error del servidor. Intenta más tarde."
                            else -> "Error ${response.code()}: ${response.message()}"
                        }
                        android.util.Log.e("CheckoutPresenter", "✗ Error al crear pedido: $errorMsg")
                        view.showError(errorMsg)
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("CheckoutPresenter", "✗ Excepción al confirmar pedido: ${e.message}", e)
                e.printStackTrace()

                withContext(Dispatchers.Main) {
                    view.hideLoading()
                    val errorMsg = when (e) {
                        is java.net.UnknownHostException -> "Sin conexión a internet"
                        is java.net.SocketTimeoutException -> "Tiempo de espera agotado"
                        else -> "Error: ${e.message ?: "Desconocido"}"
                    }
                    view.showError(errorMsg)
                }
            }
        }
    }
}

