package com.example.tiendavinilos.utils

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

// esto sirve para formatear los precios a pesos chilenos
object PriceFormatter {
    private val localeCL = Locale.Builder().setLanguage("es").setRegion("CL").build()


    fun formatChileanPesos(amount: Double?): String {
        val value = amount ?: 0.0
        val nf = NumberFormat.getCurrencyInstance(localeCL)
        // CLP no usa decimales
        nf.maximumFractionDigits = 0
        nf.currency = Currency.getInstance("CLP")
        // Algunos dispositivos agregan "CLP"; lo normalizamos a solo "$"
        return nf.format(value).replace("CLP", "$")
    }


    fun formatCLP(amount: Double): String = formatChileanPesos(amount)

    fun formatPrice(amount: Double): String = formatChileanPesos(amount)

    fun formatChileanPesos(amount: Int?): String = formatChileanPesos((amount ?: 0).toDouble())
}
