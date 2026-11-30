package com.example.loginandroid.ui.adapters;

import com.example.loginandroid.model.Producto;

/** Acciones que expondrá cada producto cuando se implemente su RecyclerView. */
public interface ProductoActionListener {
    void onAgregarAlCarrito(Producto producto, int cantidad);

    void onFavoritoCambiado(Producto producto);
}
