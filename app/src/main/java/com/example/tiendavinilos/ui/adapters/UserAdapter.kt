package com.example.tiendavinilos.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.tiendavinilos.R
import com.example.tiendavinilos.data.model.User
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip

class UserAdapter(
    private var users: List<User> = emptyList(),
    private val onClick: (User) -> Unit,
    private val onLongClick: ((User) -> Unit)? = null
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    fun submitList(newUsers: List<User>) {
        users = newUsers
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]
        holder.bind(user)
        holder.itemView.setOnClickListener { onClick(user) }
        holder.itemView.setOnLongClickListener {
            onLongClick?.invoke(user)
            onLongClick != null
        }
    }

    override fun getItemCount(): Int = users.size

    class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvUserName)
        private val tvEmail: TextView = itemView.findViewById(R.id.tvUserEmail)
        private val chipRole: Chip = itemView.findViewById(R.id.chipRole)
        private val chipStatus: Chip = itemView.findViewById(R.id.chipStatus)

        fun bind(user: User) {
            tvName.text = user.name
            tvEmail.text = user.email

            // Role chip
            if (user.role) {
                chipRole.text = "Admin"
                chipRole.setChipBackgroundColorResource(R.color.orange_primary)
            } else {
                chipRole.text = "Cliente"
                chipRole.setChipBackgroundColorResource(R.color.text_secondary)
            }

            // Status chip
            if (user.status) {
                chipStatus.text = "Activo"
                chipStatus.setChipBackgroundColorResource(R.color.success)
            } else {
                chipStatus.text = "Bloqueado"
                chipStatus.setChipBackgroundColorResource(R.color.app_error)
            }
        }
    }
}

