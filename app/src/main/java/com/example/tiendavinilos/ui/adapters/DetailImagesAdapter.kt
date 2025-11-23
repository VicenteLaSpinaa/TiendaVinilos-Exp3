package com.example.tiendavinilos.ui.adapters

import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.tiendavinilos.R
import com.example.tiendavinilos.data.model.ProductImage
import com.example.tiendavinilos.utils.ImageUrlResolver

class DetailImagesAdapter : RecyclerView.Adapter<DetailImagesAdapter.VH>() {
    private val items = mutableListOf<ProductImage>()

    fun submit(newItems: List<ProductImage>?) {
        items.clear()
        if (newItems != null) items.addAll(newItems)
        notifyDataSetChanged()
    }

    class VH(val img: ImageView) : RecyclerView.ViewHolder(img)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val iv = ImageView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                (parent.measuredWidth * 0.6).toInt(),
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            scaleType = ImageView.ScaleType.CENTER_CROP
            adjustViewBounds = true
        }
        return VH(iv)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val image = items[position]
        val url = ImageUrlResolver.resolve(image.url, image.path)

        if (url != null) {
            Glide.with(holder.img.context)
                .load(url)
                .centerCrop()
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .into(holder.img)
        } else {
            holder.img.setImageResource(R.drawable.ic_launcher_foreground)
        }
    }
}
