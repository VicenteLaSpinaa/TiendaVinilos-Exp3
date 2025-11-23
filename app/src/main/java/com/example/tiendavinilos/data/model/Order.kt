package com.example.tiendavinilos.data.model

import com.google.gson.annotations.SerializedName

data class Order(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("product_ids") val productIds: List<Int>,
    @SerializedName("status") val status: String = "pendiente",

    // Campos expandidos desde Xano (si están disponibles)
    @SerializedName("_user_id") val user: User? = null,
    @SerializedName("_product_ids") val products: List<Product>? = null
)

data class OrderRequest(
    val product_ids: List<Int>
)

