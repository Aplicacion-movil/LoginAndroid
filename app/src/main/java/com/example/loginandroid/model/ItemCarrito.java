package com.example.loginandroid.model;

import java.util.Objects;

/** Producto y cantidad guardados en el carrito local. */
public final class ItemCarrito {
    private final Producto producto;
    private final int cantidad;

    public ItemCarrito(Producto producto) {
        this(producto, 1);
    }

    public ItemCarrito(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getSubtotal() {
        return producto.getPrecio() * cantidad;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof ItemCarrito)) {
            return false;
        }
        ItemCarrito item = (ItemCarrito) object;
        return cantidad == item.cantidad && Objects.equals(producto, item.producto);
    }

    @Override
    public int hashCode() {
        return Objects.hash(producto, cantidad);
    }
}
