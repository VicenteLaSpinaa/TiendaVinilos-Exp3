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
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.*

class CartAdapter(
    private var products: List<Product>,
    private val onRemove: (Product) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    fun submitList(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart_product, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(products[position])
    }

    override fun getItemCount(): Int = products.size

    inner class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivProductImage: ImageView = itemView.findViewById(R.id.ivProductImage)
        private val tvProductName: TextView = itemView.findViewById(R.id.tvProductName)
        private val tvProductArtist: TextView = itemView.findViewById(R.id.tvProductArtist)
        private val tvProductPrice: TextView = itemView.findViewById(R.id.tvProductPrice)
        private val btnRemove: MaterialButton = itemView.findViewById(R.id.btnRemove)

        fun bind(product: Product) {
            tvProductName.text = product.name
            tvProductArtist.text = product.artist

            val format = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
            tvProductPrice.text = format.format(product.price)

            //Cargar imagen usando ImageUrlResolver
            val firstImage = product.images?.firstOrNull()
            val imageUrl = com.example.tiendavinilos.utils.ImageUrlResolver.resolve(firstImage?.url, firstImage?.path)

            if (!imageUrl.isNullOrBlank()) {
                Glide.with(itemView.context)
                    .load(imageUrl)
                    .centerCrop()
                    .placeholder(R.drawable.logo)
                    .error(R.drawable.logo)
                    .into(ivProductImage)
            } else {
                ivProductImage.setImageResource(R.drawable.logo)
            }

            btnRemove.setOnClickListener {
                onRemove(product)
            }
        }
    }
}

