package com.example.tiendavinilos.presenter.checkout

interface CheckoutView {
    fun showLoading()
    fun hideLoading()
    fun showError(message: String)
    fun showOrderSuccess(orderId: Int)
    fun showProducts(products: List<com.example.tiendavinilos.data.model.Product>)
    fun showTotal(total: Double)
}

