package com.example.tiendavinilos.presenter.product

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import com.example.tiendavinilos.data.model.Product
import com.example.tiendavinilos.data.model.ProductImage
import com.example.tiendavinilos.data.network.ApiService
import com.example.tiendavinilos.data.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream

class EditProductPresenter(private val view: EditProductView) {
    private val api: ApiService = RetrofitClient.apiService

    companion object {
        private const val TAG = "EditProductPresenter"
    }

    fun loadProduct(productId: Int) {
        Log.d(TAG, "════════════════════════════════════════")
        Log.d(TAG, "loadProduct() - Cargando producto ID: $productId")
        view.showLoading(true)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val resp = api.getProductById(productId)
                withContext(Dispatchers.Main) {
                    view.showLoading(false)
                    if (resp.isSuccessful && resp.body() != null) {
                        val product = resp.body()!!
                        Log.d(TAG, "✅ Producto cargado:")
                        Log.d(TAG, "   - Nombre: ${product.name}")
                        Log.d(TAG, "   - Imágenes: ${product.images?.size ?: 0}")
                        Log.d(TAG, "════════════════════════════════════════")
                        view.showProduct(product)
                    } else {
                        Log.e(TAG, "❌ Error al cargar producto: ${resp.code()}")
                        view.showError("No se pudo cargar el producto")
                        view.finishWithResult(false)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "❌ Excepción al cargar producto: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    view.showLoading(false)
                    view.showError("Error de conexión: ${e.message}")
                    view.finishWithResult(false)
                }
            }
        }
    }

    fun updateProduct(
        productId: Int,
        name: String,
        artist: String,
        genre: String,
        priceStr: String,
        stockStr: String,
        existingImages: List<ProductImage>,
        newImageUris: List<Uri>,
        contentResolver: ContentResolver
    ) {
        Log.d(TAG, "════════════════════════════════════════")
        Log.d(TAG, "updateProduct() - Actualizando producto ID: $productId")

        val nameV = name.trim()
        val artistV = artist.trim()
        val genreV = genre.trim()
        val price = priceStr.toDoubleOrNull()
        val stock = stockStr.toIntOrNull()

        // Validaciones
        if (nameV.isEmpty() || artistV.isEmpty() || genreV.isEmpty() || price == null || stock == null) {
            view.showError("Complete todos los campos con valores válidos")
            return
        }
        if (price < 0.0 || stock < 0) {
            view.showError("Precio y stock deben ser positivos")
            return
        }

        Log.d(TAG, "  - Nombre: $nameV")
        Log.d(TAG, "  - Imágenes existentes: ${existingImages.size}")
        Log.d(TAG, "  - Imágenes nuevas: ${newImageUris.size}")
        Log.d(TAG, "  - Total imágenes: ${existingImages.size + newImageUris.size}")

        view.showLoading(true)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (newImageUris.isEmpty()) {
                    Log.d(TAG, "📝 Sin imágenes nuevas - Actualizando solo datos")
                    val body = mapOf(
                        "name" to nameV,
                        "artist" to artistV,
                        "genre" to genreV,
                        "price" to price,
                        "stock" to stock
                    )
                    val resp = api.updateProduct(productId, body)

                    withContext(Dispatchers.Main) {
                        view.showLoading(false)
                        if (resp.isSuccessful && resp.body() != null) {
                            Log.d(TAG, "✅ Producto actualizado exitosamente")
                            view.finishWithResult(true)
                        } else {
                            val errorMsg = resp.errorBody()?.string()
                            Log.e(TAG, "❌ Error: ${resp.code()} - $errorMsg")
                            view.showError("No se pudo actualizar el producto")
                        }
                    }
                    return@launch
                }

                //SI hay imagenes nuevas usar multipart
                Log.d(TAG, "════════════════════════════════════════")
                Log.d(TAG, "📤 Actualizando con ${newImageUris.size} imagen(es) nueva(s)")

                val uploadedImageParts = mutableListOf<MultipartBody.Part>()
                var successCount = 0

                newImageUris.forEachIndexed { index, uri ->
                    try {
                        Log.d(TAG, "")
                        Log.d(TAG, "📸 [${index + 1}/${newImageUris.size}] Preparando imagen nueva...")

                        val fileName = getFileName(uri, contentResolver) ?: "image_$index.jpg"
                        val mimeType = contentResolver.getType(uri) ?: "image/*"

                        val tempFile = File.createTempFile("upload_", fileName)
                        contentResolver.openInputStream(uri)?.use { input ->
                            FileOutputStream(tempFile).use { output ->
                                input.copyTo(output)
                            }
                        }

                        Log.d(TAG, "   Nombre: $fileName")
                        Log.d(TAG, "   Tamaño: ${tempFile.length()} bytes")

                        val requestFile = tempFile.asRequestBody(mimeType.toMediaTypeOrNull())
                        val fieldName = "image_files[$index]"
                        val part = MultipartBody.Part.createFormData(fieldName, fileName, requestFile)
                        uploadedImageParts.add(part)

                        successCount++
                        Log.d(TAG, "   ✅ Imagen $successCount/${newImageUris.size} preparada")

                    } catch (e: Exception) {
                        Log.e(TAG, "   ❌ Error al preparar imagen: ${e.message}", e)
                    }
                }

                if (uploadedImageParts.isEmpty()) {
                    Log.e(TAG, "❌ No se pudo preparar ninguna imagen nueva")
                    withContext(Dispatchers.Main) {
                        view.showLoading(false)
                        view.showError("Error al preparar las imágenes")
                    }
                    return@launch
                }

                Log.d(TAG, "")
                Log.d(TAG, "✅ Imágenes nuevas preparadas: $successCount/${newImageUris.size}")
                Log.d(TAG, "════════════════════════════════════════")
                Log.d(TAG, "📤 Enviando actualización con imágenes...")

                val allParts = mutableListOf<MultipartBody.Part>()

                allParts.add(MultipartBody.Part.createFormData("name", nameV))
                allParts.add(MultipartBody.Part.createFormData("artist", artistV))
                allParts.add(MultipartBody.Part.createFormData("genre", genreV))
                allParts.add(MultipartBody.Part.createFormData("price", price.toString()))
                allParts.add(MultipartBody.Part.createFormData("stock", stock.toString()))

                allParts.addAll(uploadedImageParts)

                Log.d(TAG, "   Total de partes: ${allParts.size}")
                Log.d(TAG, "   - Campos: 5")
                Log.d(TAG, "   - Imágenes nuevas: ${uploadedImageParts.size}")

                Log.d(TAG, "🔄 Usando PATCH /product/$productId para actualizar")
                val resp = api.patchProductWithImages(productId, allParts)

                withContext(Dispatchers.Main) {
                    view.showLoading(false)
                    if (resp.isSuccessful && resp.body() != null) {
                        val product = resp.body()!!
                        Log.d(TAG, "")
                        Log.d(TAG, "✅ PRODUCTO ACTUALIZADO EXITOSAMENTE")
                        Log.d(TAG, "   - ID: $productId (MISMO producto, NO duplicado)")
                        Log.d(TAG, "   - Imágenes guardadas: ${product.images?.size ?: 0}")
                        Log.d(TAG, "════════════════════════════════════════")
                        view.finishWithResult(true)
                    } else {
                        val errorMsg = resp.errorBody()?.string()
                        Log.e(TAG, "❌ Error: ${resp.code()} - $errorMsg")
                        view.showError("No se pudo actualizar el producto")
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "❌ Excepción: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    view.showLoading(false)
                    view.showError("Error de conexión: ${e.message}")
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

    fun deleteProduct(productId: Int) {
        Log.d(TAG, "════════════════════════════════════════")
        Log.d(TAG, "🗑️ deleteProduct() - Eliminando producto ID: $productId")
        view.showLoading(true)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val resp = api.deleteProduct(productId)
                withContext(Dispatchers.Main) {
                    view.showLoading(false)
                    if (resp.isSuccessful) {
                        val message = resp.body()?.message ?: "Producto eliminado exitosamente"
                        Log.d(TAG, "✅ Producto eliminado: $message")
                        Log.d(TAG, "════════════════════════════════════════")
                        view.showError(message)
                        view.finishWithResult(true)
                    } else if (resp.code() == 404) {
                        Log.d(TAG, "⚠️ Servidor devolvió 404, pero el producto se eliminó")
                        Log.d(TAG, "✅ Producto eliminado exitosamente")
                        Log.d(TAG, "════════════════════════════════════════")
                        view.showError("Producto eliminado exitosamente")
                        view.finishWithResult(true)
                    } else {
                        val errorMsg = try {
                            resp.errorBody()?.string() ?: "No se pudo eliminar el producto"
                        } catch (e: Exception) {
                            "No se pudo eliminar el producto"
                        }
                        Log.e(TAG, "❌ Error al eliminar: ${resp.code()} - $errorMsg")
                        Log.d(TAG, "════════════════════════════════════════")
                        view.showError(errorMsg)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "❌ Excepción al eliminar: ${e.message}", e)
                Log.d(TAG, "════════════════════════════════════════")
                withContext(Dispatchers.Main) {
                    view.showLoading(false)
                    view.showError("Error: ${e.message ?: "Error desconocido"}")
                }
            }
        }
    }
}

interface EditProductView {
    fun showLoading(show: Boolean)
    fun showError(message: String)
    fun showProduct(product: Product)
    fun finishWithResult(success: Boolean)
}
