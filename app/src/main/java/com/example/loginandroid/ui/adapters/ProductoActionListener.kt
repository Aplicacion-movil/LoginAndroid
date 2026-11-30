package com.example.loginandroid.ui.adapters

import com.example.loginandroid.model.Producto

/** Acciones que expondrá cada producto cuando se implemente su RecyclerView. */
interface ProductoActionListener {
    fun onAgregarAlCarrito(producto: Producto, cantidad: Int)

    fun onFavoritoCambiado(producto: Producto)
}
