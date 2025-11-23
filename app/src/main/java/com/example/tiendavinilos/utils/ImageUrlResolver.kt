package com.example.tiendavinilos.utils

import android.util.Log
import java.net.URLDecoder

// esto Resuelve una URL de imagen combinando url y/o path,
// usando directamente las absolutas y construyendo correctamente las relativas según su prefijo
object ImageUrlResolver {
    private const val TAG = "ImageUrlResolver"
    private const val BASE_HOST = "https://x8ki-letl-twmt.n7.xano.io"

    fun resolve(url: String?, path: String?): String? {
        Log.d(TAG, "════════════════════════════════════════")
        Log.d(TAG, "resolve() llamado:")
        Log.d(TAG, "  - url: '$url'")
        Log.d(TAG, "  - path: '$path'")

        //Prioridad 1: Si url existe y no esta vacía
        if (!url.isNullOrBlank()) {
            val trimmedUrl = url.trim()

            // Decodificar si tiene caracteres codificados (%xx)
            val decodedUrl = try {
                if (trimmedUrl.contains("%")) {
                    URLDecoder.decode(trimmedUrl, "UTF-8")
                } else {
                    trimmedUrl
                }
            } catch (e: Exception) {
                Log.w(TAG, "⚠️ Error al decodificar URL, usando original: ${e.message}")
                trimmedUrl
            }

            Log.d(TAG, "  - URL decodificada: '$decodedUrl'")

            // Si ya es una URL completa, usarla directamente
            if (decodedUrl.startsWith("http", ignoreCase = true)) {
                Log.d(TAG, "✅ URL completa encontrada: $decodedUrl")
                return decodedUrl
            }

            // Si empieza con /, construir URL completa
            if (decodedUrl.startsWith("/")) {
                val fullUrl = BASE_HOST + decodedUrl
                Log.d(TAG, "✅ URL construida desde url: $fullUrl")
                return fullUrl
            }

            // Si no tiene protocolo ni /, agregarlo
            val fullUrl = "$BASE_HOST/$decodedUrl"
            Log.d(TAG, "✅ URL construida con prefijo: $fullUrl")
            return fullUrl
        }

        // Prioridad 2: Si path existe
        val p = path?.trim()
        if (p.isNullOrBlank()) {
            Log.w(TAG, "⚠️ No hay url ni path disponible, retornando null")
            return null
        }

        // Decodificar si tiene caracteres codificados (%xx)
        val decodedPath = try {
            if (p.contains("%")) {
                URLDecoder.decode(p, "UTF-8")
            } else {
                p
            }
        } catch (e: Exception) {
            Log.w(TAG, "⚠️ Error al decodificar path, usando original: ${e.message}")
            p
        }

        Log.d(TAG, "  - Path decodificado: '$decodedPath'")

        // Si path ya es una URL completa
        if (decodedPath.startsWith("http", ignoreCase = true)) {
            Log.d(TAG, "✅ Path es URL completa: $decodedPath")
            return decodedPath
        }

        // Si path empieza con / concatenar con BASE_HOST
        val result = if (decodedPath.startsWith("/")) {
            BASE_HOST + decodedPath
        } else {
            // Si no empieza con /, agregar / antes
            "$BASE_HOST/$decodedPath"
        }

        Log.d(TAG, "✅ URL construida desde path: $result")
        return result
    }
}
