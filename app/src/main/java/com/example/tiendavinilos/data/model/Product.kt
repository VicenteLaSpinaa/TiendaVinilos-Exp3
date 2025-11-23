package com.example.tiendavinilos.data.model

data class Product(
    val id: Int,
    val name: String,
    val artist: String,
    val genre: String,
    val price: Double,
    val stock: Int,
    val images: List<ProductImage>? = null
)

data class ProductImage(
    val url: String? = null,
    val path: String? = null,
    val type: String? = null,
    val name: String? = null,
    val size: Int? = null,
    val mime: String? = null,
    val access: String? = null,
    val meta: ImageMeta? = null
)

data class ImageMeta(
    val width: Int? = null,
    val height: Int? = null
)
