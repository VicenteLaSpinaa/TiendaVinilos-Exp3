package com.example.tiendavinilos.presenter.cart

import com.example.tiendavinilos.data.model.Product
import com.example.tiendavinilos.data.prefs.SessionManager
import com.example.tiendavinilos.data.repository.ProductRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CartPresenter(
    private val view: CartView,
    private val productRepository: ProductRepository,
    private val sessionManager: SessionManager
) {

    fun loadCartProducts() {
        android.util.Log.d("CartPresenter", "loadCartProducts - Iniciando carga")
        view.showLoading()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val productIds = sessionManager.getCart()
                android.util.Log.d("CartPresenter", "loadCartProducts - IDs en carrito: $productIds")

                if (productIds.isEmpty()) {
                    withContext(Dispatchers.Main) {
                        view.hideLoading()
                        view.showEmptyCart()
                        view.updateCartBadge(0)
                        android.util.Log.d("CartPresenter", "loadCartProducts - Carrito vacío")
                    }
                    return@launch
                }

                //Obtener detalles de los productos
                val products = mutableListOf<Product>()
                for (id in productIds) {
                    android.util.Log.d("CartPresenter", "loadCartProducts - Obteniendo producto ID: $id")
                    val response = productRepository.getProductById(id)
                    if (response.isSuccessful && response.body() != null) {
                        products.add(response.body()!!)
                        android.util.Log.d("CartPresenter", "loadCartProducts - Producto agregado: ${response.body()!!.name}")
                    } else {
                        android.util.Log.w("CartPresenter", "loadCartProducts - No se pudo obtener producto ID: $id")
                    }
                }

                //Calcular total con logging detallado
                android.util.Log.d("CartPresenter", "========== CALCULANDO TOTAL ==========")
                products.forEachIndexed { index, product ->
                    android.util.Log.d("CartPresenter", "Producto ${index + 1}: ${product.name} - Precio: ${product.price}")
                }
                val total = products.sumOf { it.price }
                android.util.Log.d("CartPresenter", "TOTAL CALCULADO: $total")
                android.util.Log.d("CartPresenter", "Total productos: ${products.size}")
                android.util.Log.d("CartPresenter", "======================================")

                withContext(Dispatchers.Main) {
                    view.hideLoading()
                    if (products.isEmpty()) {
                        view.showEmptyCart()
                        android.util.Log.w("CartPresenter", "loadCartProducts - No se pudieron cargar productos")
                    } else {
                        view.showProducts(products)
                        view.showTotal(total)
                        android.util.Log.d("CartPresenter", "loadCartProducts - Mostrando ${products.size} productos con total: $total")
                    }
                    view.updateCartBadge(productIds.size)
                }
            } catch (e: Exception) {
                android.util.Log.e("CartPresenter", "loadCartProducts - Error: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    view.hideLoading()
                    view.showError("Error al cargar el carrito: ${e.message}")
                }
            }
        }
    }

    fun removeFromCart(productId: Int) {
        sessionManager.removeFromCart(productId)
        loadCartProducts()
    }

    fun proceedToCheckout() {
        val productIds = sessionManager.getCart()
        if (productIds.isEmpty()) {
            view.showError("El carrito está vacío")
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val products = mutableListOf<Product>()
                for (id in productIds) {
                    val response = productRepository.getProductById(id)
                    if (response.isSuccessful && response.body() != null) {
                        products.add(response.body()!!)
                    }
                }
                val total = products.sumOf { it.price }

                withContext(Dispatchers.Main) {
                    view.navigateToCheckout(productIds, total)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    view.showError("Error: ${e.message}")
                }
            }
        }
    }

    fun getCartCount(): Int {
        return sessionManager.getCart().size
    }
}

