package com.example.tiendavinilos.data.model

import com.google.gson.annotations.SerializedName

data class LoginResponse(
    @SerializedName("authToken") val authToken: String,
    @SerializedName("id") val id: Int? = null,
    @SerializedName("userId") val userId: Int? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("role") val role: Boolean? = null,
    @SerializedName("status") val status: Boolean? = null
)
