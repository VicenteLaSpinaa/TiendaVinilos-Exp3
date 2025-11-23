package com.example.tiendavinilos.ui.admin

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.tiendavinilos.ui.admin.fragments.AdminOrdersFragment
import com.example.tiendavinilos.ui.admin.fragments.AdminProductsFragment
import com.example.tiendavinilos.ui.admin.fragments.AdminUsersFragment

class AdminPagerAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> AdminProductsFragment()
            1 -> AdminUsersFragment()
            2 -> AdminOrdersFragment()
            else -> AdminProductsFragment()
        }
    }
}

