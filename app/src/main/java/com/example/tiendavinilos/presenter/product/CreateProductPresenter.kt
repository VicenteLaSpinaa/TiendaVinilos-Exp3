package com.example.tiendavinilos.presenter.product

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import com.example.tiendavinilos.data.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream

class CreateProductPresenter(private val view: CreateProductView) {
    private val api = RetrofitClient.apiService

    companion object {
        private const val TAG = "CreateProductPresenter"
    }

    fun createProduct(
        name: String,
        artist: String,
        genre: String,
        priceStr: String,
        stockStr: String,
        imageUris: List<Uri>,
        contentResolver: ContentResolver
    ) {
        Log.d(TAG, "════════════════════════════════════════")
        Log.d(TAG, "createProduct() - Iniciando creación de producto")
        Log.d(TAG, "  - Nombre: '$name'")
        Log.d(TAG, "  - Artista: '$artist'")
        Log.d(TAG, "  - Género: '$genre'")
        Log.d(TAG, "  - Precio: '$priceStr'")
        Log.d(TAG, "  - Stock: '$stockStr'")
        Log.d(TAG, "  - Número de imágenes: ${imageUris.size}")

        val nameV = name.trim()
        val artistV = artist.trim()
        val genreV = genre.trim()
        val price = priceStr.toDoubleOrNull()
        val stock = stockStr.toIntOrNull()

        //validaciones
        if (nameV.isEmpty() || artistV.isEmpty() || genreV.isEmpty() || price == null || stock == null) {
            Log.e(TAG, "createProduct() - Error: Campos incompletos o inválidos")
            view.showError("Complete todos los campos con valores válidos")
            return
        }
        if (price < 0.0 || stock < 0) {
            Log.e(TAG, "createProduct() - Error: Precio o stock negativos")
            view.showError("Precio y stock deben ser positivos")
            return
        }

        //Imágenes opcionales por ahora
        if (imageUris.isEmpty()) {
            Log.w(TAG, "createProduct() - ⚠️ No hay imágenes seleccionadas")
            Log.w(TAG, "createProduct() - Producto se creará sin imágenes")
        }

        Log.d(TAG, "createProduct() - Validaciones OK")
        Log.d(TAG, "createProduct() - ${imageUris.size} imágenes a procesar")

        view.showLoading(true)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d(TAG, "════════════════════════════════════════")
                Log.d(TAG, "INTENTANDO CREAR PRODUCTO CON IMÁGENES")
                Log.d(TAG, "════════════════════════════════════════")

                if (imageUris.isEmpty()) {
                    Log.d(TAG, "⚠️ No hay imágenes - creando producto sin imágenes (JSON)")
                    val productData = mapOf(
                        "name" to nameV,
                        "artist" to artistV,
                        "genre" to genreV,
                        "price" to price,
                        "stock" to stock
                    )
                    val resp = api.createProduct(productData)

                    withContext(Dispatchers.Main) {
                        view.showLoading(false)
                        if (resp.isSuccessful && resp.body() != null) {
                            Log.d(TAG, "✅ Producto creado sin imágenes: ID ${resp.body()!!.id}")
                            view.onProductCreated()
                        } else {
                            val errorMsg = resp.errorBody()?.string()
                            Log.e(TAG, "❌ Error: ${resp.code()} - $errorMsg")
                            view.showError("Error: $errorMsg")
                        }
                    }
                    return@launch
                }

                //sI hay imagenes, subirlas UNA POR UNA
                Log.d(TAG, "════════════════════════════════════════")
                Log.d(TAG, "📤 ESTRATEGIA: Subir imágenes UNA POR UNA")
                Log.d(TAG, "  - ${imageUris.size} imagen(es) a subir")
                Log.d(TAG, "════════════════════════════════════════")

                val uploadedImageParts = mutableListOf<MultipartBody.Part>()
                var successCount = 0

                imageUris.forEachIndexed { index, uri ->
                    try {
                        Log.d(TAG, "")
                        Log.d(TAG, "📸 [${index + 1}/${imageUris.size}] Preparando imagen...")
                        Log.d(TAG, "   URI: $uri")

                        val fileName = getFileName(uri, contentResolver) ?: "image_$index.jpg"
                        Log.d(TAG, "   Nombre archivo: $fileName")

                        val mimeType = contentResolver.getType(uri) ?: "image/*"
                        Log.d(TAG, "   MIME type: $mimeType")

                        val tempFile = File.createTempFile("upload_", fileName)
                        contentResolver.openInputStream(uri)?.use { input ->
                            FileOutputStream(tempFile).use { output ->
                                input.copyTo(output)
                            }
                        }

                        Log.d(TAG, "   Tamaño: ${tempFile.length()} bytes")

                        // Crear RequestBody del archivo
                        val requestFile = tempFile.asRequestBody(mimeType.toMediaTypeOrNull())

                        val fieldName = "image_files[$index]"  // ← CAMBIO: Agregar índice
                        val part = MultipartBody.Part.createFormData(fieldName, fileName, requestFile)
                        uploadedImageParts.add(part)

                        successCount++
                        Log.d(TAG, "   ✅ Parte creada:")
                        Log.d(TAG, "      - Campo: \"$fieldName\"")
                        Log.d(TAG, "      - Archivo: \"$fileName\"")
                        Log.d(TAG, "      - Headers: ${part.headers}")
                        Log.d(TAG, "   ✅ Imagen $successCount/${imageUris.size} agregada")

                    } catch (e: Exception) {
                        Log.e(TAG, "   ❌ Error al preparar imagen: ${e.message}", e)
                    }
                }

                if (uploadedImageParts.isEmpty()) {
                    Log.e(TAG, "")
                    Log.e(TAG, "❌ No se pudo preparar ninguna imagen")
                    withContext(Dispatchers.Main) {
                        view.showLoading(false)
                        view.showError("Error al preparar las imágenes")
                    }
                    return@launch
                }

                Log.d(TAG, "")
                Log.d(TAG, "✅ Imágenes preparadas: $successCount/${imageUris.size}")
                Log.d(TAG, "════════════════════════════════════════")

                Log.d(TAG, "📤 Enviando producto con $successCount imagen(es)...")

                val allParts = mutableListOf<MultipartBody.Part>()

                allParts.add(MultipartBody.Part.createFormData("name", nameV))
                allParts.add(MultipartBody.Part.createFormData("artist", artistV))
                allParts.add(MultipartBody.Part.createFormData("genre", genreV))
                allParts.add(MultipartBody.Part.createFormData("price", price.toString()))
                allParts.add(MultipartBody.Part.createFormData("stock", stock.toString()))

                Log.d(TAG, "   ✓ Campos de texto agregados: 5")

                allParts.addAll(uploadedImageParts)

                Log.d(TAG, "   ✓ Imágenes agregadas: ${uploadedImageParts.size}")
                Log.d(TAG, "")
                Log.d(TAG, "📋 RESUMEN FINAL ANTES DE ENVIAR:")
                Log.d(TAG, "   Total de partes MultipartBody: ${allParts.size}")
                Log.d(TAG, "   - Partes de campos de texto: 5")
                Log.d(TAG, "   - Partes de imágenes (image_files): ${uploadedImageParts.size}")
                Log.d(TAG, "")
                Log.d(TAG, "🔍 DETALLE DE TODAS LAS PARTES:")
                allParts.forEachIndexed { idx, part ->
                    val headers = part.headers
                    val contentDisposition = headers?.get("Content-Disposition")
                    Log.d(TAG, "   Parte [$idx]: $contentDisposition")
                }
                Log.d(TAG, "════════════════════════════════════════")

                val resp = api.createProductAllParts(parts = allParts)

                withContext(Dispatchers.Main) {
                    view.showLoading(false)
                    if (resp.isSuccessful && resp.body() != null) {
                        val product = resp.body()!!
                        Log.d(TAG, "")
                        Log.d(TAG, "════════════════════════════════════════")
                        Log.d(TAG, "✅ PRODUCTO CREADO EXITOSAMENTE")
                        Log.d(TAG, "════════════════════════════════════════")
                        Log.d(TAG, "  ID: ${product.id}")
                        Log.d(TAG, "  Nombre: ${product.name}")
                        Log.d(TAG, "  Imágenes guardadas: ${product.images?.size ?: 0}")
                        Log.d(TAG, "")
                        product.images?.forEachIndexed { idx, img ->
                            Log.d(TAG, "  📷 Imagen ${idx + 1}:")
                            Log.d(TAG, "     - name: ${img.name}")
                            Log.d(TAG, "     - url: ${img.url}")
                            Log.d(TAG, "     - size: ${img.size} bytes")
                        }
                        Log.d(TAG, "════════════════════════════════════════")

                        if ((product.images?.size ?: 0) < successCount) {
                            Log.w(TAG, "⚠️ ADVERTENCIA: Se prepararon $successCount imágenes pero solo se guardaron ${product.images?.size ?: 0}")
                            Log.w(TAG, "⚠️ El problema está en el servidor (Xano) no procesando todas las imágenes")
                        }

                        view.onProductCreated()
                    } else {
                        val errorMsg = try {
                            resp.errorBody()?.string()
                        } catch (_: Exception) {
                            null
                        }
                        Log.e(TAG, "")
                        Log.e(TAG, "════════════════════════════════════════")
                        Log.e(TAG, "❌ ERROR AL CREAR PRODUCTO")
                        Log.e(TAG, "════════════════════════════════════════")
                        Log.e(TAG, "  Código: ${resp.code()}")
                        Log.e(TAG, "  Mensaje: ${resp.message()}")
                        if (errorMsg != null) {
                            Log.e(TAG, "  Body: $errorMsg")
                        }
                        Log.e(TAG, "════════════════════════════════════════")
                        view.showError("No se pudo crear el producto${if (!errorMsg.isNullOrBlank()) ": $errorMsg" else ""}")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "createProduct() - ✗ Excepción: ${e.message}", e)
                Log.d(TAG, "════════════════════════════════════════")
                withContext(Dispatchers.Main) {
                    view.showLoading(false)
                    view.showError("Error al crear producto: ${e.message}")
                }
            }
        }
    }

    private fun getFileName(uri: Uri, contentResolver: ContentResolver): String? {
        var result: String? = null
        if (uri.scheme == "content") {
            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val columnIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (columnIndex != -1) {
                        result = cursor.getString(columnIndex)
                    }
                }
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/') ?: -1
            if (cut != -1) {
                result = result?.substring(cut + 1)
            }
        }
        return result
    }
}

interface CreateProductView {
    fun showLoading(show: Boolean)
    fun showError(message: String)
    fun onProductCreated()
}
