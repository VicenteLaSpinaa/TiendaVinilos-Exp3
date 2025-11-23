package com.example.tiendavinilos.ui.adapters

import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.tiendavinilos.R
import com.example.tiendavinilos.data.model.ProductImage
import com.example.tiendavinilos.utils.ImageUrlResolver

class ProductImagePagerAdapter : RecyclerView.Adapter<ProductImagePagerAdapter.ImageViewHolder>() {

    private val images = mutableListOf<ProductImage>()

    fun submitList(newImages: List<ProductImage>?) {
        images.clear()
        if (!newImages.isNullOrEmpty()) {
            images.addAll(newImages)
        }
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val imageView = ImageView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        return ImageViewHolder(imageView)
    }

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        val image = images[position]
        val url = ImageUrlResolver.resolve(image.url, image.path)

        android.util.Log.d("ProductImagePagerAdapter", "Cargando imagen $position: url='${image.url}', path='${image.path}' -> final='$url'")

        if (url != null) {
            Glide.with(holder.imageView.context)
                .load(url)
                .centerCrop()
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .listener(object : com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable> {
                    override fun onLoadFailed(
                        e: com.bumptech.glide.load.engine.GlideException?,
                        model: Any?,
                        target: com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable>?,
                        isFirstResource: Boolean
                    ): Boolean {
                        android.util.Log.e("ProductImagePagerAdapter", "Error cargando imagen $position: ${e?.message}")
                        return false
                    }

                    override fun onResourceReady(
                        resource: android.graphics.drawable.Drawable?,
                        model: Any?,
                        target: com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable>?,
                        dataSource: com.bumptech.glide.load.DataSource?,
                        isFirstResource: Boolean
                    ): Boolean {
                        android.util.Log.d("ProductImagePagerAdapter", "✓ Imagen $position cargada")
                        return false
                    }
                })
                .into(holder.imageView)
        } else {
            android.util.Log.w("ProductImagePagerAdapter", "URL null para imagen $position, usando placeholder")
            holder.imageView.setImageResource(R.drawable.ic_launcher_foreground)
        }
    }

    override fun getItemCount(): Int = images.size

    class ImageViewHolder(val imageView: ImageView) : RecyclerView.ViewHolder(imageView)
}
