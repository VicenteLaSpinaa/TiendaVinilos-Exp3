package com.example.tiendavinilos.data.prefs

import android.content.Context
import android.content.SharedPreferences
import com.example.tiendavinilos.data.model.LoginResponse
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SessionManager(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val gson = Gson()

    companion object {
        private const val PREFS_NAME = "tienda_vinilos_prefs"
        private const val KEY_AUTH_TOKEN = "auth_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_ROLE = "role"
        private const val KEY_STATUS = "status"
    }

    fun saveSession(response: LoginResponse) {
        val resolvedId = response.id ?: response.userId ?: -1
        val name = response.name ?: ""
        val email = response.email ?: ""
        val role = response.role ?: false
        val status = response.status ?: true

        prefs.edit().apply {
            putString(KEY_AUTH_TOKEN, response.authToken)
            putInt(KEY_USER_ID, resolvedId)
            putString(KEY_USER_NAME, name)
            putString(KEY_USER_EMAIL, email)
            putBoolean(KEY_ROLE, role)
            putBoolean(KEY_STATUS, status)
            commit()
        }

        //Limpia todos los carritos al iniciar sesion
        clearAllCarts()
        android.util.Log.d("SessionManager", "saveSession - Carrito reseteado al iniciar sesión")
    }

    fun getToken(): String? = prefs.getString(KEY_AUTH_TOKEN, null)

    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)

    fun getUserName(): String? = prefs.getString(KEY_USER_NAME, null)

    fun getUserEmail(): String? = prefs.getString(KEY_USER_EMAIL, null)

    fun getRole(): Boolean = prefs.getBoolean(KEY_ROLE, false)

    fun getStatus(): Boolean = prefs.getBoolean(KEY_STATUS, true)

    fun isLoggedIn(): Boolean = getToken() != null

    fun logout() {
        // NO usar clear() porque borra TODO incluyendo el carrito
        // Solo borrar las claves de sesión específicas
        prefs.edit().apply {
            remove(KEY_AUTH_TOKEN)
            remove(KEY_USER_ID)
            remove(KEY_USER_NAME)
            remove(KEY_USER_EMAIL)
            remove(KEY_ROLE)
            remove(KEY_STATUS)
            commit()
        }
        android.util.Log.d("SessionManager", "logout - Sesión cerrada (carrito preservado)")
    }

    // Carrito simulado - Local Storage
    fun saveToCart(productId: Int): Boolean {
        try {
            val userId = getUserId()
            android.util.Log.d("SessionManager", "saveToCart - userId: $userId, productId: $productId")

            if (userId == -1) {
                android.util.Log.w("SessionManager", "saveToCart - Usuario no logueado")
                return false
            }

            // Usar CartHelper como método principal
            val success = com.example.tiendavinilos.utils.CartHelper.addToCart(context, userId, productId)

            // También guardar con el método tradicional como respaldo
            if (success) {
                val cartKey = "cart_user_$userId"
                val cart = getCart().toMutableList()
                if (!cart.contains(productId)) {
                    cart.add(productId)
                    val cartJson = gson.toJson(cart)
                    prefs.edit().putString(cartKey, cartJson).commit()
                }
            }

            android.util.Log.d("SessionManager", "saveToCart - Success: $success")
            return success
        } catch (e: Exception) {
            android.util.Log.e("SessionManager", "saveToCart - Error: ${e.message}", e)
            return false
        }
    }

    fun getCart(): List<Int> {
        try {
            val userId = getUserId()
            if (userId == -1) {
                android.util.Log.w("SessionManager", "getCart - Usuario no logueado")
                return emptyList()
            }

            // Primero intentar con CartHelper
            val cartFromHelper = com.example.tiendavinilos.utils.CartHelper.getCartItems(context, userId)
            if (cartFromHelper.isNotEmpty()) {
                android.util.Log.d("SessionManager", "getCart - Cart desde Helper: $cartFromHelper")
                return cartFromHelper
            }

            // Si CartHelper está vacío, intentar con método tradicional
            val cartKey = "cart_user_$userId"
            val cartJson = prefs.getString(cartKey, null)

            if (cartJson.isNullOrEmpty()) {
                android.util.Log.d("SessionManager", "getCart - Carrito vacío para usuario $userId")
                return emptyList()
            }

            val type = object : TypeToken<List<Int>>() {}.type
            val cart = gson.fromJson<List<Int>>(cartJson, type) ?: emptyList()
            android.util.Log.d("SessionManager", "getCart - Cart recuperado: $cart")
            return cart
        } catch (e: Exception) {
            android.util.Log.e("SessionManager", "getCart - Error: ${e.message}", e)
            return emptyList()
        }
    }

    fun removeFromCart(productId: Int): Boolean {
        try {
            val userId = getUserId()
            if (userId == -1) return false

            // Usar CartHelper
            val success = com.example.tiendavinilos.utils.CartHelper.removeFromCart(context, userId, productId)

            // También remover con método tradicional
            if (success) {
                val cartKey = "cart_user_$userId"
                val cart = getCart().toMutableList()
                cart.remove(productId)
                val cartJson = gson.toJson(cart)
                prefs.edit().putString(cartKey, cartJson).commit()
            }

            android.util.Log.d("SessionManager", "removeFromCart - productId: $productId, success: $success")
            return success
        } catch (e: Exception) {
            android.util.Log.e("SessionManager", "removeFromCart - Error: ${e.message}", e)
            return false
        }
    }

    fun clearCart(): Boolean {
        try {
            val userId = getUserId()
            if (userId == -1) return false

            // Usar CartHelper
            val success = com.example.tiendavinilos.utils.CartHelper.clearCart(context, userId)

            // También limpiar con método tradicional
            if (success) {
                val cartKey = "cart_user_$userId"
                prefs.edit().remove(cartKey).commit()
            }

            android.util.Log.d("SessionManager", "clearCart - success: $success")
            return success
        } catch (e: Exception) {
            android.util.Log.e("SessionManager", "clearCart - Error: ${e.message}", e)
            return false
        }
    }

    /**
     * Limpiar todos los carritos de todos los usuarios
     * Se llama al iniciar sesión para resetear el carrito
     */
    fun clearAllCarts(): Boolean {
        try {
            val editor = prefs.edit()

            // Obtener todas las claves y eliminar las que contengan "cart_user_"
            val allEntries = prefs.all
            for (key in allEntries.keys) {
                if (key.startsWith("cart_user_")) {
                    editor.remove(key)
                }
            }

            // También limpiar del CartHelper preferences
            val cartPrefs = context.getSharedPreferences("cart_preferences", Context.MODE_PRIVATE)
            val cartEditor = cartPrefs.edit()
            val cartEntries = cartPrefs.all
            for (key in cartEntries.keys) {
                if (key.startsWith("cart_user_")) {
                    cartEditor.remove(key)
                }
            }

            val success = editor.commit() && cartEditor.commit()
            android.util.Log.d("SessionManager", "clearAllCarts - Todos los carritos limpiados: $success")
            return success
        } catch (e: Exception) {
            android.util.Log.e("SessionManager", "clearAllCarts - Error: ${e.message}", e)
            return false
        }
    }

    fun getCartCount(): Int {
        val userId = getUserId()
        if (userId == -1) return 0
        return com.example.tiendavinilos.utils.CartHelper.getCartCount(context, userId)
    }

    fun isInCart(productId: Int): Boolean {
        val userId = getUserId()
        if (userId == -1) return false
        return com.example.tiendavinilos.utils.CartHelper.isInCart(context, userId, productId)
    }
}
