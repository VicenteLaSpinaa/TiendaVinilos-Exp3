package com.example.tiendavinilos.presenter.auth

interface RegisterView {
    fun showLoading(show: Boolean)
    fun showError(message: String)
    fun navigateToMenu()
}

