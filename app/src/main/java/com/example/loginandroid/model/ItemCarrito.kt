package com.example.loginandroid.model

/** Producto y cantidad guardados en el carrito local. */
data class ItemCarrito(
    val producto: Producto,
    val cantidad: Int = 1,
) {
    val subtotal: Double
        get() = producto.precio * cantidad
}
