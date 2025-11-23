package com.example.tiendavinilos.presenter.menu

import com.example.tiendavinilos.data.network.RetrofitClient
import com.example.tiendavinilos.data.prefs.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MenuPresenter(
    private val view: MenuView,
    private val sessionManager: SessionManager
) {
    private val api = RetrofitClient.apiService
    private var fullList: List<com.example.tiendavinilos.data.model.Product> = emptyList()

    fun loadUserGreeting() {
        //Intenta traer del backend para tener datos frescos
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = api.getMe()
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        val user = response.body()!!
                        view.showWelcomeName(user.name)
                    } else {
                        //Fallback a lo guardado localmente
                        val localName = sessionManager.getUserName() ?: "Usuario"
                        view.showWelcomeName(localName)
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    val localName = sessionManager.getUserName() ?: "Usuario"
                    view.showWelcomeName(localName)
                }
            }
        }
    }

    fun loadProducts() {
        android.util.Log.d("MenuPresenter", "loadProducts - Iniciando carga de productos")
        view.showProductsLoading(true)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                android.util.Log.d("MenuPresenter", "loadProducts - Llamando API...")
                val response = api.getProducts()

                withContext(Dispatchers.Main) {
                    view.showProductsLoading(false)

                    if (response.isSuccessful) {
                        val products = response.body()
                        android.util.Log.d("MenuPresenter", "loadProducts - Respuesta exitosa: ${products?.size ?: 0} productos")

                        if (products != null && products.isNotEmpty()) {
                            fullList = products
                            view.showProducts(fullList)
                            android.util.Log.d("MenuPresenter", "loadProducts - Productos mostrados correctamente")
                        } else {
                            android.util.Log.w("MenuPresenter", "loadProducts - Lista de productos vacía")
                            fullList = emptyList()
                            view.showProducts(fullList)
                            // Solo mostrar error si es la primera carga
                            if (fullList.isEmpty()) {
                                view.showError("No hay productos disponibles")
                            }
                        }
                    } else {
                        android.util.Log.e("MenuPresenter", "loadProducts - Error en respuesta: ${response.code()} - ${response.message()}")
                        //solo mostrar error si no tenemos productos cargados previamente
                        if (fullList.isEmpty()) {
                            view.showError("Error al cargar productos. Intenta de nuevo.")
                        }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("MenuPresenter", "loadProducts - Excepción: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    view.showProductsLoading(false)
                    //solo mostrar error si no tenemos productos cargados
                    if (fullList.isEmpty()) {
                        view.showError("Error de conexión. Verifica tu internet.")
                    }
                }
            }
        }
    }

    fun onSearchQuery(query: String?) {
        val q = query?.trim()?.lowercase().orEmpty()
        val filtered = if (q.isBlank()) fullList else fullList.filter {
            it.name.lowercase().contains(q) || it.artist.lowercase().contains(q) || it.genre.lowercase().contains(q)
        }
        view.showProducts(filtered)
    }

    fun deleteProduct(productId: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val resp = api.deleteProduct(productId)
                withContext(Dispatchers.Main) {
                    if (resp.isSuccessful) {
                        val message = resp.body()?.message ?: "Producto eliminado exitosamente"
                        view.showError(message)
                        //refrescar desde el servidor para asegurar consistencia
                        loadProducts()
                    } else if (resp.code() == 404) {
                        //Caso especial xano devuelve 404 despues de eliminar
                        // El producto se elimino correctamente pero el servidor devuelve NOT_FOUND
                        view.showError("Producto eliminado exitosamente")
                        //Refrescar el listado de todos modos
                        loadProducts()
                    } else {
                        val errorMsg = try {
                            resp.errorBody()?.string() ?: "No se pudo eliminar el producto"
                        } catch (e: Exception) {
                            "No se pudo eliminar el producto"
                        }
                        view.showError(errorMsg)
                        //Intentar recargar de todos modos por si acaso se elimino
                        loadProducts()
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

interface MenuView {
    fun showWelcomeName(name: String)
    fun showProducts(products: List<com.example.tiendavinilos.data.model.Product>)
    fun showProductsLoading(show: Boolean)
    fun showError(message: String)
}
