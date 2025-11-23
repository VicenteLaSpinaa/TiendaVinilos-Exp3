package com.example.tiendavinilos.ui.product

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tiendavinilos.R
import com.example.tiendavinilos.data.network.RetrofitClient
import com.example.tiendavinilos.data.prefs.SessionManager
import com.example.tiendavinilos.databinding.ActivityCreateProductBinding
import com.example.tiendavinilos.presenter.product.CreateProductPresenter
import com.example.tiendavinilos.presenter.product.CreateProductView
import com.example.tiendavinilos.ui.adapters.ImagePreviewAdapter

class CreateProductActivity : AppCompatActivity(), CreateProductView {

    private lateinit var binding: ActivityCreateProductBinding
    private lateinit var presenter: CreateProductPresenter
    private lateinit var imagesAdapter: ImagePreviewAdapter
    private val selectedUris = mutableListOf<Uri>()

    companion object {
        private const val MAX_IMAGES = 5 // Maximo de imagenes permitidas
    }

    //Activity Result API para seleccionar imagenes
    private val pickImagesLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            handleImageSelection(result.data)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //Asegurar que Retrofit tenga el SessionManager con token
        val session = SessionManager(this)
        if (!session.getRole()) {
            Toast.makeText(this, R.string.access_restricted, Toast.LENGTH_LONG).show()
            finish()
            return
        }
        RetrofitClient.setSessionManager(session)
        presenter = CreateProductPresenter(this)

        setupImagesUi()

        binding.btnPickImages.setOnClickListener { pickImages() }
        binding.btnCreate.setOnClickListener {
            presenter.createProduct(
                binding.etName.text.toString(),
                binding.etArtist.text.toString(),
                binding.etGenre.text.toString(),
                binding.etPrice.text.toString(),
                binding.etStock.text.toString(),
                selectedUris,
                contentResolver
            )
        }
        binding.btnCancel.setOnClickListener { finish() }
    }

    private fun setupImagesUi() {
        imagesAdapter = ImagePreviewAdapter(emptyList())
        binding.recyclerImages.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.recyclerImages.adapter = imagesAdapter
    }

    private fun pickImages() {
        android.util.Log.d("CreateProductActivity", "pickImages() - Abriendo selector de imágenes")
        android.util.Log.d("CreateProductActivity", "  EXTRA_ALLOW_MULTIPLE = true")
        android.util.Log.d("CreateProductActivity", "  MAX_IMAGES = $MAX_IMAGES")

        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            addCategory(Intent.CATEGORY_OPENABLE)
        }

        //Título que indica claramente que se pueden seleccionar múltiples imágenes
        val chooserIntent = Intent.createChooser(intent, "Selecciona hasta $MAX_IMAGES imágenes")
        pickImagesLauncher.launch(chooserIntent)
    }

    private fun handleImageSelection(data: Intent?) {
        selectedUris.clear()
        android.util.Log.d("CreateProductActivity", "════════════════════════════════════════")
        android.util.Log.d("CreateProductActivity", "handleImageSelection - Imágenes seleccionadas")

        data?.let {
            val clip = it.clipData
            if (clip != null) {
                //Mu ltiples imagenes seleccionadas
                android.util.Log.d("CreateProductActivity", "clipData != null - ${clip.itemCount} imágenes detectadas")
                val count = minOf(clip.itemCount, MAX_IMAGES) // Limitar a MAX_IMAGES

                for (i in 0 until count) {
                    clip.getItemAt(i)?.uri?.let { uri ->
                        selectedUris.add(uri)
                        android.util.Log.d("CreateProductActivity", "  Imagen ${i+1}: $uri")
                    }
                }

                //Informar si se excedio el límite
                if (clip.itemCount > MAX_IMAGES) {
                    android.util.Log.w("CreateProductActivity", "⚠️ Se excedió el límite: ${clip.itemCount} > $MAX_IMAGES")
                    Toast.makeText(
                        this,
                        getString(R.string.images_limit_exceeded, clip.itemCount, MAX_IMAGES),
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    android.util.Log.d("CreateProductActivity", "✓ $count imagen(es) dentro del límite")
                    Toast.makeText(
                        this,
                        getString(R.string.images_selected, count),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } else {
                //Una sola imagen seleccionada
                android.util.Log.d("CreateProductActivity", "clipData == null - Una sola imagen")
                it.data?.let { uri ->
                    selectedUris.add(uri)
                    android.util.Log.d("CreateProductActivity", "  Imagen única: $uri")
                    Toast.makeText(this, getString(R.string.one_image_selected), Toast.LENGTH_SHORT).show()
                }
            }
        }

        android.util.Log.d("CreateProductActivity", "Total agregado a selectedUris: ${selectedUris.size}")
        android.util.Log.d("CreateProductActivity", "════════════════════════════════════════")

        imagesAdapter.submit(selectedUris)
        updateImageCounter()
    }

    private fun updateImageCounter() {
        if (selectedUris.isEmpty()) {
            binding.tvImageCount.visibility = View.GONE
        } else {
            binding.tvImageCount.visibility = View.VISIBLE
            binding.tvImageCount.text = getString(
                R.string.images_selected_count,
                selectedUris.size,
                MAX_IMAGES
            )

            //Cambiar color segun cantidad
            val color = when {
                selectedUris.size >= MAX_IMAGES -> getColor(R.color.success)      // Verde
                selectedUris.size >= 3 -> getColor(R.color.warning)                // Naranja
                else -> getColor(R.color.text_dim)                                 // Gris tenue
            }
            binding.tvImageCount.setTextColor(color)
        }
    }

    override fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnCreate.isEnabled = !show
        binding.btnPickImages.isEnabled = !show
    }

    override fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onProductCreated() {
        Toast.makeText(this, R.string.product_created, Toast.LENGTH_SHORT).show()
        setResult(RESULT_OK)
        finish()
    }
}
