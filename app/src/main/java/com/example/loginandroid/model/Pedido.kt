package com.example.loginandroid.model

/** Datos necesarios para confirmar un pedido. */
data class Pedido(
    val id: Long? = null,
    val clienteNombre: String,
    val direccion: String,
    val items: List<ItemCarrito>,
) {
    val total: Double
        get() = items.sumOf(ItemCarrito::subtotal)
}
