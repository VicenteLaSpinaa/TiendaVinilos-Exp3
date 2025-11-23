package com.example.tiendavinilos.ui.admin

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.tiendavinilos.R
import com.example.tiendavinilos.data.prefs.SessionManager
import com.example.tiendavinilos.databinding.ActivityAdminPanelBinding
import com.google.android.material.tabs.TabLayoutMediator

class AdminPanelActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminPanelBinding
    private lateinit var pagerAdapter: AdminPagerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminPanelBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val session = SessionManager(this)
        if (!session.getRole()) {
            Toast.makeText(this, R.string.access_restricted, Toast.LENGTH_LONG).show()
            finish()
            return
        }

        setupToolbar()
        setupViewPager()
        setupTabs()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupViewPager() {
        pagerAdapter = AdminPagerAdapter(this)
        binding.viewPager.adapter = pagerAdapter

    }

    private fun setupTabs() {
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            when (position) {
                0 -> {
                    tab.text = getString(R.string.tab_products)
                    tab.setIcon(R.drawable.ic_product)
                }
                1 -> {
                    tab.text = getString(R.string.tab_users)
                    tab.setIcon(R.drawable.ic_users)
                }
                2 -> {
                    tab.text = getString(R.string.tab_orders)
                    tab.setIcon(R.drawable.ic_orders)
                }
            }
        }.attach()
    }
}

