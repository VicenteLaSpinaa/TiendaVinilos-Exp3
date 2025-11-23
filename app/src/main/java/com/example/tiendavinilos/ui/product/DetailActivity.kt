package com.example.tiendavinilos.ui.product

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.tiendavinilos.R
import com.example.tiendavinilos.data.model.Product
import com.example.tiendavinilos.data.network.RetrofitClient
import com.example.tiendavinilos.data.prefs.SessionManager
import com.example.tiendavinilos.databinding.ActivityDetailBinding
import com.example.tiendavinilos.presenter.product.DetailPresenter
import com.example.tiendavinilos.presenter.product.DetailView
import com.example.tiendavinilos.ui.adapters.ProductImagePagerAdapter
import com.example.tiendavinilos.utils.PriceFormatter

class DetailActivity : AppCompatActivity(), DetailView {

    companion object { const val EXTRA_PRODUCT_ID = "extra_product_id" }

    private lateinit var binding: ActivityDetailBinding
    private lateinit var presenter: DetailPresenter
    private lateinit var imagePagerAdapter: ProductImagePagerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val session = SessionManager(this)
        RetrofitClient.setSessionManager(session)

        //Configurar ViewPager2 para carrusel de imagenes
        imagePagerAdapter = ProductImagePagerAdapter()
        binding.viewPagerImages.adapter = imagePagerAdapter

        //Configurar botones de navegacion
        binding.btnPrevImage.setOnClickListener {
            val current = binding.viewPagerImages.currentItem
            if (current > 0) {
                binding.viewPagerImages.currentItem = current - 1
            }
        }

        binding.btnNextImage.setOnClickListener {
            val current = binding.viewPagerImages.currentItem
            if (current < (imagePagerAdapter.itemCount - 1)) {
                binding.viewPagerImages.currentItem = current + 1
            }
        }

        //Listener para actualizar indicador
        binding.viewPagerImages.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateNavigationButtons(position)
            }
        })

        //Configurar toolbar
        binding.toolbar.setNavigationOnClickListener { finish() }

        presenter = DetailPresenter(this, session)
        val productId = intent.getIntExtra(EXTRA_PRODUCT_ID, -1)
        if (productId == -1) {
            Toast.makeText(this, "Producto inválido", Toast.LENGTH_LONG).show()
            finish(); return
        }
        presenter.loadProduct(productId)

        binding.btnAddToCart.setOnClickListener { presenter.onAddToCartClicked() }
    }

    override fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnAddToCart.isEnabled = !show
    }

    override fun showError(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
    }

    override fun showProduct(p: Product) {
        binding.tvName.text = p.name
        binding.tvArtist.text = p.artist
        binding.tvGenre.text = p.genre
        binding.tvPrice.text = PriceFormatter.formatPrice(p.price)
        binding.tvStock.text = "${p.stock}"

        //Configurar carrusel de imágenes
        val images = p.images
        if (!images.isNullOrEmpty()) {
            imagePagerAdapter.submitList(images)

            //Mostrar controles solo si hay más de 1 imagen
            if (images.size > 1) {
                binding.btnPrevImage.visibility = View.VISIBLE
                binding.btnNextImage.visibility = View.VISIBLE
                binding.tvImageIndicator.visibility = View.VISIBLE
                updateNavigationButtons(0)
            } else {
                binding.btnPrevImage.visibility = View.GONE
                binding.btnNextImage.visibility = View.GONE
                binding.tvImageIndicator.visibility = View.GONE
            }
        } else {
            // Sinimagenes
            imagePagerAdapter.submitList(emptyList())
            binding.btnPrevImage.visibility = View.GONE
            binding.btnNextImage.visibility = View.GONE
            binding.tvImageIndicator.visibility = View.GONE
        }
    }

    private fun updateNavigationButtons(position: Int) {
        val totalImages = imagePagerAdapter.itemCount
        if (totalImages > 1) {
            binding.tvImageIndicator.text = "${position + 1}/$totalImages"
            binding.btnPrevImage.alpha = if (position > 0) 1f else 0.3f
            binding.btnNextImage.alpha = if (position < totalImages - 1) 1f else 0.3f
        }
    }

    override fun productAddedToCart() {
        //Usar Snackbar para mejor visibilidad
        com.google.android.material.snackbar.Snackbar.make(
            binding.root,
            R.string.added_to_cart,
            com.google.android.material.snackbar.Snackbar.LENGTH_LONG
        ).setAction("IR AL CARRITO") {
            startActivity(android.content.Intent(this, com.example.tiendavinilos.ui.cart.CartActivity::class.java))
        }.show()

        android.util.Log.d("DetailActivity", "productAddedToCart - Producto agregado exitosamente")
    }
}

