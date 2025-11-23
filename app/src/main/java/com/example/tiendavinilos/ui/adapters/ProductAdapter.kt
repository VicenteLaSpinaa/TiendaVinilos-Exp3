package com.example.tiendavinilos.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.tiendavinilos.R
import com.example.tiendavinilos.data.model.Product
import com.example.tiendavinilos.utils.ImageUrlResolver
import com.example.tiendavinilos.utils.PriceFormatter

class ProductAdapter(
    private var items: List<Product>,
    private val onClick: (Product) -> Unit,
    private val onLongClick: ((Product) -> Unit)? = null
) : RecyclerView.Adapter<ProductAdapter.VH>() {

    fun submitList(list: List<Product>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product, parent, false)
        return VH(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.bind(item)
        holder.itemView.setOnClickListener { onClick(item) }
        holder.itemView.setOnLongClickListener {
            onLongClick?.invoke(item)
            onLongClick != null
        }
    }

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        private val imgCover: ImageView = view.findViewById(R.id.imgCover)
        private val tvName: TextView = view.findViewById(R.id.tvName)
        private val tvPrice: TextView = view.findViewById(R.id.tvPrice)

        fun bind(p: Product) {
            android.util.Log.d("ProductAdapter", "════════════════════════════════════════")
            android.util.Log.d("ProductAdapter", "bind() - Producto ID: ${p.id}")
            android.util.Log.d("ProductAdapter", "bind() - Nombre: '${p.name}'")
            android.util.Log.d("ProductAdapter", "bind() - Precio: ${p.price}")
            android.util.Log.d("ProductAdapter", "bind() - Número de imágenes: ${p.images?.size ?: 0}")

            tvName.text = if (p.name.isNotBlank()) p.name else itemView.context.getString(R.string.unnamed_product)
            tvPrice.text = PriceFormatter.formatPrice(p.price)

            val firstImage = p.images?.firstOrNull()

            if (firstImage != null) {
                android.util.Log.d("ProductAdapter", "bind() - Primera imagen encontrada:")
                android.util.Log.d("ProductAdapter", "  - url: '${firstImage.url}'")
                android.util.Log.d("ProductAdapter", "  - path: '${firstImage.path}'")
                android.util.Log.d("ProductAdapter", "  - name: '${firstImage.name}'")
                android.util.Log.d("ProductAdapter", "  - type: '${firstImage.type}'")
            } else {
                android.util.Log.w("ProductAdapter", "bind() - No hay imágenes disponibles")
            }

            val imageUrl = ImageUrlResolver.resolve(firstImage?.url, firstImage?.path)
            android.util.Log.d("ProductAdapter", "bind() - URL final para Glide: '$imageUrl'")

            if (!imageUrl.isNullOrBlank()) {
                android.util.Log.d("ProductAdapter", "bind() - Cargando imagen con Glide...")
                Glide.with(imgCover.context)
                    .load(imageUrl)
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
                            android.util.Log.e("ProductAdapter", "bind() - ERROR al cargar imagen: ${e?.message}")
                            e?.logRootCauses("ProductAdapter")
                            return false
                        }

                        override fun onResourceReady(
                            resource: android.graphics.drawable.Drawable?,
                            model: Any?,
                            target: com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable>?,
                            dataSource: com.bumptech.glide.load.DataSource?,
                            isFirstResource: Boolean
                        ): Boolean {
                            android.util.Log.d("ProductAdapter", "bind() - ✓ Imagen cargada exitosamente")
                            return false
                        }
                    })
                    .into(imgCover)
            } else {
                android.util.Log.w("ProductAdapter", "bind() - imageUrl es null/blank, usando placeholder")
                imgCover.setImageResource(R.drawable.ic_launcher_foreground)
            }
            android.util.Log.d("ProductAdapter", "════════════════════════════════════════")
        }
    }
}
