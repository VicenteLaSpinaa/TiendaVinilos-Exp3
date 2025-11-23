package com.example.tiendavinilos.utils

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken


 // Helper para gestionar el carrito de compras local
 // Proporciona persistencia local usando SharedPreferences ya que el carro funciona de forma local

object CartHelper {

    private const val PREFS_NAME = "cart_preferences"
    private const val CART_KEY_PREFIX = "cart_user_"
    private val gson = Gson()



    fun addToCart(context: Context, userId: Int, productId: Int): Boolean {
        return try {
            val prefs = getPreferences(context)
            val cart = getCartItems(context, userId).toMutableList()

            if (!cart.contains(productId)) {
                cart.add(productId)
                saveCart(prefs, userId, cart)
                android.util.Log.d("CartHelper", "Producto $productId agregado al carrito. Total: ${cart.size}")
                true
            } else {
                android.util.Log.d("CartHelper", "Producto $productId ya existe en el carrito")
                false
            }
        } catch (e: Exception) {
            android.util.Log.e("CartHelper", "Error al agregar al carrito: ${e.message}", e)
            false
        }
    }


    fun getCartItems(context: Context, userId: Int): List<Int> {
        return try {
            val prefs = getPreferences(context)
            val key = getCartKey(userId)
            val json = prefs.getString(key, null)

            if (json.isNullOrEmpty()) {
                emptyList()
            } else {
                val type = object : TypeToken<List<Int>>() {}.type
                gson.fromJson<List<Int>>(json, type) ?: emptyList()
            }
        } catch (e: Exception) {
            android.util.Log.e("CartHelper", "Error al obtener carrito: ${e.message}", e)
            emptyList()
        }
    }


    fun removeFromCart(context: Context, userId: Int, productId: Int): Boolean {
        return try {
            val prefs = getPreferences(context)
            val cart = getCartItems(context, userId).toMutableList()
            val removed = cart.remove(productId)

            if (removed) {
                saveCart(prefs, userId, cart)
                android.util.Log.d("CartHelper", "Producto $productId removido del carrito. Total: ${cart.size}")
            }

            removed
        } catch (e: Exception) {
            android.util.Log.e("CartHelper", "Error al remover del carrito: ${e.message}", e)
            false
        }
    }


    fun clearCart(context: Context, userId: Int): Boolean {
        return try {
            val prefs = getPreferences(context)
            val key = getCartKey(userId)
            prefs.edit().remove(key).commit()
            android.util.Log.d("CartHelper", "Carrito limpiado para usuario $userId")
            true
        } catch (e: Exception) {
            android.util.Log.e("CartHelper", "Error al limpiar carrito: ${e.message}", e)
            false
        }
    }


    fun getCartCount(context: Context, userId: Int): Int {
        return getCartItems(context, userId).size
    }


    fun isInCart(context: Context, userId: Int, productId: Int): Boolean {
        return getCartItems(context, userId).contains(productId)
    }


    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private fun getCartKey(userId: Int): String {
        return "$CART_KEY_PREFIX$userId"
    }

    private fun saveCart(prefs: SharedPreferences, userId: Int, cart: List<Int>): Boolean {
        val key = getCartKey(userId)
        val json = gson.toJson(cart)
        return prefs.edit().putString(key, json).commit()
    }
}

