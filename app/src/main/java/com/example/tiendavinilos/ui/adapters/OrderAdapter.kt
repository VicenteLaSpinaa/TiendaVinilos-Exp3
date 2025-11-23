package com.example.tiendavinilos.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.tiendavinilos.R
import com.example.tiendavinilos.data.model.Order
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderAdapter(
    private var orders: List<Order> = emptyList(),
    private val onAccept: ((Order) -> Unit)? = null,
    private val onReject: ((Order) -> Unit)? = null,
    private val onClick: ((Order) -> Unit)? = null
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    fun submitList(newOrders: List<Order>) {
        orders = newOrders
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        holder.bind(order, onAccept, onReject, onClick)
    }

    override fun getItemCount(): Int = orders.size

    class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvOrderId: TextView = itemView.findViewById(R.id.tvOrderId)
        private val tvOrderDate: TextView = itemView.findViewById(R.id.tvOrderDate)
        private val tvOrderUser: TextView = itemView.findViewById(R.id.tvOrderUser)
        private val tvProductCount: TextView = itemView.findViewById(R.id.tvProductCount)
        private val tvProductList: TextView = itemView.findViewById(R.id.tvProductList)
        private val chipStatus: Chip = itemView.findViewById(R.id.chipStatus)
        private val btnAccept: MaterialButton? = itemView.findViewById(R.id.btnAccept)
        private val btnReject: MaterialButton? = itemView.findViewById(R.id.btnReject)

        fun bind(
            order: Order,
            onAccept: ((Order) -> Unit)?,
            onReject: ((Order) -> Unit)?,
            onClick: ((Order) -> Unit)?
        ) {
            val ctx = itemView.context

            tvOrderId.text = ctx.getString(R.string.order_number, order.id)

            // Mostrar nombre del usuario si está disponible
            tvOrderUser.text = if (order.user != null) {
                "Usuario: ${order.user.name} (ID: ${order.userId})"
            } else {
                ctx.getString(R.string.order_user_label, order.userId)
            }

            tvProductCount.text = ctx.getString(R.string.order_product_count, order.productIds.size)

            if (!order.products.isNullOrEmpty()) {
                val productList = order.products.joinToString("\n") { product ->
                    "• ${product.name} - ${product.artist} (ID: ${product.id})"
                }
                tvProductList.text = productList
                tvProductList.visibility = View.VISIBLE
            } else {
                val productIds = order.productIds.joinToString(", ") { "ID: $it" }
                tvProductList.text = "Productos: $productIds"
                tvProductList.visibility = View.VISIBLE
            }

            val dateText = order.createdAt?.let { raw ->
                val ts = raw.toLongOrNull()
                if (ts != null && ts > 0) {
                    val date = Date(ts)
                    val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                    formatter.format(date)
                } else {
                    raw
                }
            } ?: ctx.getString(R.string.order_no_date)
            tvOrderDate.text = dateText

            // Status chip (usar strings definidos)
            when (order.status.lowercase()) {
                "pendiente" -> {
                    chipStatus.text = ctx.getString(R.string.order_status_pendiente)
                    chipStatus.setChipBackgroundColorResource(R.color.orange_primary)
                }
                "confirmado" -> {
                    chipStatus.text = ctx.getString(R.string.order_status_confirmado)
                    chipStatus.setChipBackgroundColorResource(R.color.success)
                }
                "rechazado" -> {
                    chipStatus.text = ctx.getString(R.string.order_status_rechazado)
                    chipStatus.setChipBackgroundColorResource(R.color.app_error)
                }
                "enviado" -> {
                    chipStatus.text = ctx.getString(R.string.order_status_enviado)
                    chipStatus.setChipBackgroundColorResource(R.color.success)
                }
                else -> {
                    chipStatus.text = order.status
                    chipStatus.setChipBackgroundColorResource(R.color.text_secondary)
                }
            }

            val isPending = order.status.equals("pendiente", ignoreCase = true)
            btnAccept?.visibility = if (isPending) View.VISIBLE else View.GONE
            btnReject?.visibility = if (isPending) View.VISIBLE else View.GONE

            btnAccept?.setOnClickListener { onAccept?.invoke(order) }
            btnReject?.setOnClickListener { onReject?.invoke(order) }
            itemView.setOnClickListener { onClick?.invoke(order) }
        }
    }
}
