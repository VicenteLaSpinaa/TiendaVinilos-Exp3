package com.example.tiendavinilos.data.model

// Representa el objeto de archivo que devuelve Xano al subir
// Coincide con el esquema esperado en el campo images del Product


data class FileObject(
    val access: String,
    val path: String,
    val name: String,
    val type: String,
    val size: Int,
    val mime: String,
    val meta: Map<String, Any>?,
    val url: String
)

