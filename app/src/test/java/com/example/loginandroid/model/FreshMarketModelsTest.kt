package com.example.loginandroid.model

import org.junit.Assert.assertEquals
import org.junit.Test

class FreshMarketModelsTest {
    private val producto = Producto(
        id = 1,
        nombre = "Leche",
        categoria = "Lácteos",
        precio = 1.15,
        imagenUrl = "https://example.com/leche.png",
        stock = 8,
    )

    @Test
    fun itemCarrito_calculaSubtotalSegunCantidad() {
        val item = ItemCarrito(producto = producto, cantidad = 2)

        assertEquals(2.30, item.subtotal, 0.001)
    }

    @Test
    fun pedido_sumaElTotalDeSusItems() {
        val pedido = Pedido(
            clienteNombre = "Laura Martínez",
            direccion = "Calle Mayor 14",
            items = listOf(
                ItemCarrito(producto = producto, cantidad = 2),
                ItemCarrito(producto = producto.copy(id = 2, precio = 2.89), cantidad = 1),
            ),
        )

        assertEquals(5.19, pedido.total, 0.001)
    }
}
