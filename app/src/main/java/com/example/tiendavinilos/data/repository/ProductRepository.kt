package com.example.tiendavinilos.data.repository

import com.example.tiendavinilos.data.model.ApiMessage
import com.example.tiendavinilos.data.model.Product
import com.example.tiendavinilos.data.network.ApiService
import retrofit2.Response

class ProductRepository(private val api: ApiService) {

    suspend fun getProducts(): Response<List<Product>> {
        return api.getProducts()
    }

    suspend fun getProductById(productId: Int): Response<Product> {
        return api.getProductById(productId)
    }

    suspend fun createProduct(body: Map<String, Any>): Response<Product> {
        return api.createProduct(body)
    }

    suspend fun updateProduct(productId: Int, body: Map<String, Any>): Response<Product> {
        return api.updateProduct(productId, body)
    }

    suspend fun patchProduct(productId: Int, body: Map<String, Any>): Response<Product> {
        return api.patchProduct(productId, body)
    }

    suspend fun deleteProduct(productId: Int): Response<ApiMessage> {
        return api.deleteProduct(productId)
    }
}

