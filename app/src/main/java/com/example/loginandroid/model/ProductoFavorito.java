package com.example.loginandroid.model;

/** Datos del catálogo guardados para consultar y añadir el producto sin conexión. */
public final class ProductoFavorito {
    private final long id;
    private final String nombre;
    private final double precio;
    private final String categoria;
    private final String imagenUrl;

    public ProductoFavorito(long id, String nombre, double precio, String categoria, String imagenUrl) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.categoria = categoria;
        this.imagenUrl = imagenUrl;
    }

    public long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }
}
