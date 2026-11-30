package com.example.loginandroid.model;

import java.util.Objects;

/** Producto disponible en el catálogo de FreshMarket. */
public final class Producto {
    private final long id;
    private final String nombre;
    private final String categoria;
    private final double precio;
    private final String imagenUrl;
    private final int stock;
    private final boolean favorito;

    public Producto(
            long id,
            String nombre,
            String categoria,
            double precio,
            String imagenUrl,
            int stock
    ) {
        this(id, nombre, categoria, precio, imagenUrl, stock, false);
    }

    public Producto(
            long id,
            String nombre,
            String categoria,
            double precio,
            String imagenUrl,
            int stock,
            boolean favorito
    ) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.imagenUrl = imagenUrl;
        this.stock = stock;
        this.favorito = favorito;
    }

    public long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public double getPrecio() {
        return precio;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public int getStock() {
        return stock;
    }

    public boolean esFavorito() {
        return favorito;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Producto)) {
            return false;
        }
        Producto producto = (Producto) object;
        return id == producto.id
                && Double.compare(precio, producto.precio) == 0
                && stock == producto.stock
                && favorito == producto.favorito
                && Objects.equals(nombre, producto.nombre)
                && Objects.equals(categoria, producto.categoria)
                && Objects.equals(imagenUrl, producto.imagenUrl);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nombre, categoria, precio, imagenUrl, stock, favorito);
    }
}
