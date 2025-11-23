package com.example.tiendavinilos.data.network

import com.example.tiendavinilos.data.model.ApiMessage
import com.example.tiendavinilos.data.model.LoginRequest
import com.example.tiendavinilos.data.model.LoginResponse
import com.example.tiendavinilos.data.model.Product
import com.example.tiendavinilos.data.model.User
import com.example.tiendavinilos.data.model.Order
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Auth endpoints
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @POST("auth/signup")
    suspend fun signup(@Body body: Map<String, @JvmSuppressWildcards String>): Response<LoginResponse>

    @GET("auth/me")
    suspend fun getMe(): Response<User>

    @PATCH("auth/me")
    suspend fun updateMe(@Body body: Map<String, @JvmSuppressWildcards String>): Response<User>

    // Product endpoints (public)
    @GET("product")
    suspend fun getProducts(): Response<List<Product>>

    @GET("product/{product_id}")
    suspend fun getProductById(@Path("product_id") productId: Int): Response<Product>

    // Product endpoints (admin only) - JSON (sin imagenes)
    @POST("product")
    suspend fun createProduct(@Body body: Map<String, @JvmSuppressWildcards Any>): Response<Product>

    // Product endpoints (admin only) - Multipart (CON imágenes)
    @Multipart
    @POST("product")
    suspend fun createProductWithImages(
        @Part("name") name: okhttp3.RequestBody,
        @Part("artist") artist: okhttp3.RequestBody,
        @Part("genre") genre: okhttp3.RequestBody,
        @Part("price") price: okhttp3.RequestBody,
        @Part("stock") stock: okhttp3.RequestBody,
        @Part imageParts: List<MultipartBody.Part>
    ): Response<Product>


    @Multipart
    @POST("product")
    suspend fun createProductAllParts(
        @Part parts: List<MultipartBody.Part>
    ): Response<Product>

    @Multipart
    @POST("product")
    suspend fun createProductWithPartMap(
        @PartMap fields: Map<String, @JvmSuppressWildcards okhttp3.RequestBody>,
        @Part images: List<MultipartBody.Part>
    ): Response<Product>

    @PUT("product/{product_id}")
    suspend fun updateProduct(
        @Path("product_id") productId: Int,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Product>

    @PATCH("product/{product_id}")
    suspend fun patchProduct(
        @Path("product_id") productId: Int,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Product>

    // PATCH con multipart para actualizar producto con imagenes
    @Multipart
    @PATCH("product/{product_id}")
    suspend fun patchProductWithImages(
        @Path("product_id") productId: Int,
        @Part parts: List<MultipartBody.Part>
    ): Response<Product>

    @DELETE("product/{product_id}")
    suspend fun deleteProduct(@Path("product_id") productId: Int): Response<ApiMessage>


    // User management endpoints (ADMIN ONLY)
    // Nota:Estos endpoints requieren autenticacion con token de admin (role=true)
    @GET("users")
    suspend fun getAllUsers(): Response<List<User>>

    @POST("admin/users")
    suspend fun createUser(@Body body: Map<String, @JvmSuppressWildcards Any>): Response<User>

    @GET("admin/users/{user_id}")
    suspend fun getUserById(@Path("user_id") userId: Int): Response<User>

    @PATCH("admin/users/{user_id}")
    suspend fun patchUser(
        @Path("user_id") userId: Int,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<User>

    @DELETE("admin/users/{user_id}")
    suspend fun deleteUser(@Path("user_id") userId: Int): Response<ApiMessage>


    // Orders endpoints (usuario regular)
    @GET("orders")
    suspend fun getOrders(): Response<List<Order>>

    @POST("orders")
    suspend fun createOrder(@Body body: Map<String, @JvmSuppressWildcards Any>): Response<Order>

    @GET("orders/{order_id}")
    suspend fun getOrderById(@Path("order_id") orderId: Int): Response<Order>

    @PATCH("orders/{order_id}")
    suspend fun updateOrderStatus(
        @Path("order_id") orderId: Int,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Order>

    //Admin orders endpoints (requiere role=true)
    @GET("admin/orders")
    suspend fun getAllOrders(): Response<List<Order>>

    @PATCH("admin/orders/{order_id}")
    suspend fun updateOrderStatusAdmin(
        @Path("order_id") orderId: Int,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Order>

    @DELETE("admin/orders/{order_id}")
    suspend fun deleteOrder(@Path("order_id") orderId: Int): Response<ApiMessage>
}
