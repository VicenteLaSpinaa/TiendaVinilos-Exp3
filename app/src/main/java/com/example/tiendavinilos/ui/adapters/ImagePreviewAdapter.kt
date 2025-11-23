package com.example.tiendavinilos.ui.adapters

import android.graphics.Color
import android.net.Uri
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ImagePreviewAdapter(private var items: List<Uri>) : RecyclerView.Adapter<ImagePreviewAdapter.ViewHolder>() {

    inner class ViewHolder(val container: FrameLayout) : RecyclerView.ViewHolder(container) {
        val imageView: ImageView = container.getChildAt(0) as ImageView
        val badge: TextView = container.getChildAt(1) as TextView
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

        return ViewHolder(container)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val uri = items[position]
        holder.imageView.setImageURI(uri)
        holder.imageView.contentDescription = "preview_image_$position"

        if (position == 0 && items.isNotEmpty()) {
            holder.badge.visibility = android.view.View.VISIBLE
        } else {
            holder.badge.visibility = android.view.View.GONE
        }
    }

    override fun getItemCount(): Int = items.size

    fun submit(newItems: List<Uri>) {
        items = newItems.toList()
        notifyDataSetChanged()
    }
}

