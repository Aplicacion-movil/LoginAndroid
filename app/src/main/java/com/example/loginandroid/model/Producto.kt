package com.example.loginandroid.model

/** Producto disponible en el catálogo de FreshMarket. */
data class Producto(
    val id: Long,
    val nombre: String,
    val categoria: String,
    val precio: Double,
    val imagenUrl: String,
    val stock: Int,
    val esFavorito: Boolean = false,
)
