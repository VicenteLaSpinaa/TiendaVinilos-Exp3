package com.example.tiendavinilos.presenter.product

import com.example.tiendavinilos.data.network.RetrofitClient
import com.example.tiendavinilos.data.prefs.SessionManager
import com.example.tiendavinilos.data.model.Product
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetailPresenter(
    private val view: DetailView,
    private val sessionManager: SessionManager
) {
    private val api = RetrofitClient.apiService
    private var product: Product? = null

    fun loadProduct(productId: Int) {
        view.showLoading(true)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val resp = api.getProductById(productId)
                withContext(Dispatchers.Main) {
                    view.showLoading(false)
                    if (resp.isSuccessful && resp.body() != null) {
                        product = resp.body()
                        view.showProduct(product!!)
                    } else {
                        view.showError("No se pudo cargar el producto")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    view.showLoading(false)
                    view.showError("Error: ${e.message}")
                }
            }
        }
    }

    fun onAddToCartClicked() {
        val p = product ?: run {
            android.util.Log.w("DetailPresenter", "onAddToCartClicked - Producto es null")
            view.showError("Error: Producto no disponible")
            return
        }

        val userId = sessionManager.getUserId()
        if (userId == -1) {
            android.util.Log.w("DetailPresenter", "onAddToCartClicked - Usuario no logueado")
            view.showError("Debes iniciar sesión para agregar al carrito")
            return
        }

        android.util.Log.d("DetailPresenter", "onAddToCartClicked - Agregando producto ${p.id} al carrito (userId: $userId)")

        val success = sessionManager.saveToCart(p.id)

        if (success) {
            //verificar que se guardo
            val cartCount = sessionManager.getCartCount()
            android.util.Log.d("DetailPresenter", "onAddToCartClicked - ✓ Producto añadido. Items en carrito: $cartCount")
            view.productAddedToCart()
        } else {
            android.util.Log.e("DetailPresenter", "onAddToCartClicked - ✗ Fallo al añadir producto")
            view.showError("No se pudo agregar al carrito. Intenta de nuevo.")
        }
    }
}

interface DetailView {
    fun showLoading(show: Boolean)
    fun showError(msg: String)
    fun showProduct(p: Product)
    fun productAddedToCart()
}

