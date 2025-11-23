package com.example.tiendavinilos.ui.adapters

import android.graphics.Color
import android.net.Uri
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.tiendavinilos.R
import com.example.tiendavinilos.data.model.ProductImage
import com.example.tiendavinilos.utils.ImageUrlResolver


class MixedImagePreviewAdapter(
    private var existingImages: List<ProductImage>,
    private var newImageUris: List<Uri>,
    private val onRemoveExisting: ((Int) -> Unit)? = null,
    private val onRemoveNew: ((Int) -> Unit)? = null
) : RecyclerView.Adapter<MixedImagePreviewAdapter.ViewHolder>() {

    companion object {
        private const val TYPE_EXISTING = 0
        private const val TYPE_NEW = 1
    }

    inner class ViewHolder(val container: FrameLayout) : RecyclerView.ViewHolder(container) {
        val imageView: ImageView = container.getChildAt(0) as ImageView
        val badge: TextView = container.getChildAt(1) as TextView
        val removeButton: TextView = container.getChildAt(2) as TextView
    }

    override fun getItemViewType(position: Int): Int {
        return if (position < existingImages.size) TYPE_EXISTING else TYPE_NEW
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val density = parent.context.resources.displayMetrics.density
        val sizePx = (120 * density).toInt() // 120dp square
        val marginPx = (8 * density).toInt()

        val container = FrameLayout(parent.context).apply {
            layoutParams = ViewGroup.MarginLayoutParams(sizePx, sizePx).apply {
                setMargins(marginPx, 0, marginPx, 0)
            }
        }

        val imageView = ImageView(parent.context).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            scaleType = ImageView.ScaleType.CENTER_CROP
            adjustViewBounds = true
        }
        container.addView(imageView)

        val badge = TextView(parent.context).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.TOP or Gravity.END
                setMargins((4 * density).toInt(), (4 * density).toInt(), (4 * density).toInt(), 0)
            }
            text = "★"
            textSize = 16f
            setTextColor(Color.parseColor("#FF9800")) // Naranja
            setPadding(
                (4 * density).toInt(),
                (2 * density).toInt(),
                (4 * density).toInt(),
                (2 * density).toInt()
            )
            setBackgroundColor(Color.parseColor("#99000000")) // Fondo semi-transparente
            visibility = android.view.View.GONE
        }
        container.addView(badge)

        val removeButton = TextView(parent.context).apply {
            layoutParams = FrameLayout.LayoutParams(
                (24 * density).toInt(),
                (24 * density).toInt()
            ).apply {
                gravity = Gravity.TOP or Gravity.START
                setMargins((4 * density).toInt(), (4 * density).toInt(), 0, 0)
            }
            text = "✕"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, 0)
            setBackgroundColor(Color.parseColor("#99FF0000")) // Rojo semi-transparente
            visibility = android.view.View.VISIBLE
        }
        container.addView(removeButton)

        return ViewHolder(container)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val type = getItemViewType(position)

        holder.badge.visibility = if (position == 0 && itemCount > 0) {
            android.view.View.VISIBLE
        } else {
            android.view.View.GONE
        }

        when (type) {
            TYPE_EXISTING -> {
                val image = existingImages[position]
                val imageUrl = ImageUrlResolver.resolve(image.url, image.path)

                if (!imageUrl.isNullOrBlank()) {
                    Glide.with(holder.imageView.context)
                        .load(imageUrl)
                        .centerCrop()
                        .placeholder(R.drawable.ic_launcher_foreground)
                        .error(R.drawable.ic_launcher_foreground)
                        .into(holder.imageView)
                } else {
                    holder.imageView.setImageResource(R.drawable.ic_launcher_foreground)
                }

                holder.imageView.contentDescription = "existing_image_$position"

                holder.removeButton.setOnClickListener {
                    onRemoveExisting?.invoke(position)
                }
            }
            TYPE_NEW -> {
                val localPosition = position - existingImages.size
                val uri = newImageUris[localPosition]

                holder.imageView.setImageURI(uri)
                holder.imageView.contentDescription = "new_image_$localPosition"

                holder.removeButton.setOnClickListener {
                    onRemoveNew?.invoke(localPosition)
                }
            }
        }
    }

    override fun getItemCount(): Int = existingImages.size + newImageUris.size

    fun updateImages(existing: List<ProductImage>, newUris: List<Uri>) {
        existingImages = existing.toList()
        newImageUris = newUris.toList()
        notifyDataSetChanged()
    }
}

