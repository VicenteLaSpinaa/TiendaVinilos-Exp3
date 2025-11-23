package com.example.tiendavinilos.presenter.cart

interface CartView {
    fun showLoading()
    fun hideLoading()
    fun showProducts(products: List<com.example.tiendavinilos.data.model.Product>)
    fun showEmptyCart()
    fun showTotal(total: Double)
    fun showError(message: String)
    fun navigateToCheckout(productIds: List<Int>, total: Double)
    fun updateCartBadge(count: Int)
}

