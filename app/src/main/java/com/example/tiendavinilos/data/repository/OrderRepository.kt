package com.example.tiendavinilos.data.repository

import com.example.tiendavinilos.data.model.Order
import com.example.tiendavinilos.data.network.ApiService
import retrofit2.Response

class OrderRepository(private val api: ApiService) {

    suspend fun createOrder(productIds: List<Int>): Response<Order> {
        val body = mapOf("product_ids" to productIds)
        android.util.Log.d("OrderRepository", "createOrder - Body: $body")
        android.util.Log.d("OrderRepository", "createOrder - ProductIds: $productIds")

        val response = api.createOrder(body)
        android.util.Log.d("OrderRepository", "createOrder - Response Code: ${response.code()}")

        return response
    }

    suspend fun getOrders(): Response<List<Order>> {
        return api.getOrders()
    }

    suspend fun getOrderById(orderId: Int): Response<Order> {
        return api.getOrderById(orderId)
    }

    suspend fun updateOrderStatus(orderId: Int, status: String): Response<Order> {
        val body = mapOf("status" to status)
        return api.updateOrderStatus(orderId, body)
    }

    suspend fun getAllOrdersAdmin(): Response<List<Order>> {
        return api.getAllOrders()
    }
}

