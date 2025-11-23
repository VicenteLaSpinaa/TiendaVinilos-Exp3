package com.example.tiendavinilos.ui.product

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tiendavinilos.R
import com.example.tiendavinilos.data.model.Product
import com.example.tiendavinilos.data.model.ProductImage
import com.example.tiendavinilos.data.network.RetrofitClient
import com.example.tiendavinilos.data.prefs.SessionManager
import com.example.tiendavinilos.databinding.ActivityEditProductBinding
import com.example.tiendavinilos.presenter.product.EditProductPresenter
import com.example.tiendavinilos.presenter.product.EditProductView
import com.example.tiendavinilos.ui.adapters.MixedImagePreviewAdapter

class EditProductActivity : AppCompatActivity(), EditProductView {

    companion object {
        const val EXTRA_PRODUCT_ID = "extra_product_id"
        private const val REQ_PICK_IMAGES = 3001
        private const val MAX_IMAGES = 5
        private const val TAG = "EditProductActivity"
    }

    private lateinit var binding: ActivityEditProductBinding
    private lateinit var presenter: EditProductPresenter
    private lateinit var imagesAdapter: MixedImagePreviewAdapter
    private var productId: Int = -1
    private val existingImages = mutableListOf<ProductImage>()
    private val selectedUris = mutableListOf<Uri>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val session = SessionManager(this)
        if (!session.getRole()) {
            Toast.makeText(this, R.string.access_restricted, Toast.LENGTH_LONG).show()
            finish()
            return
        }
        RetrofitClient.setSessionManager(session)
        presenter = EditProductPresenter(this)

        productId = intent.getIntExtra(EXTRA_PRODUCT_ID, -1)
        if (productId == -1) {
            Toast.makeText(this, R.string.invalid_product, Toast.LENGTH_LONG).show()
            finish()
            return
        }

        setupImagesUi()

        presenter.loadProduct(productId)

        binding.btnPickImages.setOnClickListener { pickImages() }
        binding.btnSave.setOnClickListener {
            presenter.updateProduct(
                productId,
                binding.etName.text.toString(),
                binding.etArtist.text.toString(),
                binding.etGenre.text.toString(),
                binding.etPrice.text.toString(),
                binding.etStock.text.toString(),
                existingImages, // Imágenes que ya tiene el producto
                selectedUris,   // Imágenes nuevas seleccionadas
                contentResolver
            )
        }
        binding.btnDelete.setOnClickListener { confirmDelete() }
        binding.btnCancel.setOnClickListener { finish() }
    }

    private fun setupImagesUi() {
        imagesAdapter = MixedImagePreviewAdapter(
            existingImages = existingImages,
            newImageUris = selectedUris,
            onRemoveExisting = { position ->
                Log.d(TAG, "Eliminando imagen existente en posición: $position")
                existingImages.removeAt(position)
                updateImagePreview()
            },
            onRemoveNew = { position ->
                Log.d(TAG, "Eliminando imagen nueva en posición: $position")
                selectedUris.removeAt(position)
                updateImagePreview()
            }
        )
        binding.recyclerImages.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.recyclerImages.adapter = imagesAdapter
    }

    private fun updateImagePreview() {
        imagesAdapter.updateImages(existingImages, selectedUris)
        updateImageCounter()
    }

    private fun updateImageCounter() {
        val totalImages = existingImages.size + selectedUris.size

        //Usar try-catch en caso de que el binding aún no se haya actualizado
        try {
            if (totalImages == 0) {
                binding.tvImageCount.visibility = View.GONE
            } else {
                binding.tvImageCount.visibility = View.VISIBLE
                binding.tvImageCount.text = "$totalImages / $MAX_IMAGES imágenes"

                //Cambiar color segun cantidad
                val color = when {
                    totalImages >= MAX_IMAGES -> android.graphics.Color.parseColor("#4CAF50") // Verde
                    totalImages >= 3 -> android.graphics.Color.parseColor("#FF9800") // Naranja
                    else -> android.graphics.Color.parseColor("#757575") // Gris
                }
                binding.tvImageCount.setTextColor(color)
            }
        } catch (e: Exception) {
            Log.w(TAG, "tvImageCount no disponible aún: ${e.message}")
        }
    }

    private fun pickImages() {
        val currentTotal = existingImages.size + selectedUris.size
        if (currentTotal >= MAX_IMAGES) {
            Toast.makeText(
                this,
                "Ya tienes $MAX_IMAGES imágenes. Elimina algunas antes de agregar nuevas.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        Log.d(TAG, "pickImages() - Imágenes actuales: $currentTotal / $MAX_IMAGES")

        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            addCategory(Intent.CATEGORY_OPENABLE)
        }

        val remaining = MAX_IMAGES - currentTotal
        val chooserIntent = Intent.createChooser(intent, "Selecciona hasta $remaining imagen(es) más")
        startActivityForResult(chooserIntent, REQ_PICK_IMAGES)
    }

    private fun confirmDelete() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(getString(R.string.title_delete_product))
            .setMessage(getString(R.string.msg_delete_product_confirm))
            .setPositiveButton(getString(R.string.action_delete)) { _, _ ->
                presenter.deleteProduct(productId)
            }
            .setNegativeButton(getString(R.string.action_cancel), null)
            .show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_PICK_IMAGES && resultCode == RESULT_OK) {
            Log.d(TAG, "════════════════════════════════════════")
            Log.d(TAG, "onActivityResult - Imágenes seleccionadas")

            val newUris = mutableListOf<Uri>()
            data?.let {
                val clip = it.clipData
                if (clip != null) {
                    // Múltiples imágenes seleccionadas
                    Log.d(TAG, "clipData != null - ${clip.itemCount} imágenes detectadas")
                    for (i in 0 until clip.itemCount) {
                        clip.getItemAt(i)?.uri?.let { uri ->
                            newUris.add(uri)
                            Log.d(TAG, "  Nueva imagen ${i+1}: $uri")
                        }
                    }
                } else {
                    // Una sola imagen seleccionada
                    Log.d(TAG, "clipData == null - Una sola imagen")
                    it.data?.let { uri ->
                        newUris.add(uri)
                        Log.d(TAG, "  Imagen única: $uri")
                    }
                }
            }

            //Calcular cuántas imagenes podemos agregar
            val currentTotal = existingImages.size + selectedUris.size
            val remaining = MAX_IMAGES - currentTotal
            val toAdd = minOf(newUris.size, remaining)

            Log.d(TAG, "Imágenes actuales: $currentTotal")
            Log.d(TAG, "Nuevas seleccionadas: ${newUris.size}")
            Log.d(TAG, "Espacio disponible: $remaining")
            Log.d(TAG, "Se agregarán: $toAdd")

            // Agregar solo las que caben
            for (i in 0 until toAdd) {
                selectedUris.add(newUris[i])
            }

            if (newUris.size > toAdd) {
                Toast.makeText(
                    this,
                    "Se seleccionaron ${newUris.size} imágenes. Solo se agregaron las primeras $toAdd para no exceder el límite de $MAX_IMAGES.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                Toast.makeText(
                    this,
                    "$toAdd imagen(es) agregada(s)",
                    Toast.LENGTH_SHORT
                ).show()
            }

            Log.d(TAG, "Total de imágenes ahora: ${existingImages.size + selectedUris.size}")
            Log.d(TAG, "════════════════════════════════════════")

            updateImagePreview()
        }
    }

    override fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnSave.isEnabled = !show
        binding.btnDelete.isEnabled = !show
    }

    override fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun showProduct(product: Product) {
        Log.d(TAG, "════════════════════════════════════════")
        Log.d(TAG, "showProduct() - Cargando producto para editar")
        Log.d(TAG, "  - ID: ${product.id}")
        Log.d(TAG, "  - Nombre: ${product.name}")
        Log.d(TAG, "  - Imágenes existentes: ${product.images?.size ?: 0}")

        binding.etName.setText(product.name)
        binding.etArtist.setText(product.artist)
        binding.etGenre.setText(product.genre)
        binding.etPrice.setText(product.price.toString())
        binding.etStock.setText(product.stock.toString())

        // Cargar imagenes existentes
        existingImages.clear()
        product.images?.let { images ->
            existingImages.addAll(images)
            Log.d(TAG, "  Imágenes cargadas:")
            images.forEachIndexed { idx, img ->
                Log.d(TAG, "    [$idx] ${img.name} - ${img.url}")
            }
        }

        // Limpiar imagenes nuevas seleccionadas
        selectedUris.clear()

        // Actualizar preview
        updateImagePreview()

        Log.d(TAG, "════════════════════════════════════════")
    }

    override fun finishWithResult(success: Boolean) {
        if (success) {
            setResult(RESULT_OK)
        }
        finish()
    }
}
