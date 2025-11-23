package com.example.tiendavinilos.ui.splash

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.tiendavinilos.data.network.RetrofitClient
import com.example.tiendavinilos.data.prefs.SessionManager
import com.example.tiendavinilos.databinding.ActivitySplashBinding
import com.example.tiendavinilos.ui.auth.LoginActivity
import com.example.tiendavinilos.ui.menu.MenuActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        RetrofitClient.setSessionManager(sessionManager)

        // Sin espera artificial validamos y navegamos cuando termine
        proceed()
    }

    private fun proceed() {
        lifecycleScope.launch(Dispatchers.Main) {
            // Confiar en la sesión guardada localmente
            if (sessionManager.isLoggedIn()) {
                // Usuario tiene sesion guardada ir directo al menú
                val goToLogin = false
                navigate(if (goToLogin) Dest.LOGIN else Dest.MENU)
            } else {
                navigate(Dest.LOGIN)
            }
        }
    }

    private enum class Dest { LOGIN, MENU }

    private fun navigate(dest: Dest) {
        val intent = when (dest) {
            Dest.MENU -> Intent(this, MenuActivity::class.java)
            Dest.LOGIN -> Intent(this, LoginActivity::class.java)
        }
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
