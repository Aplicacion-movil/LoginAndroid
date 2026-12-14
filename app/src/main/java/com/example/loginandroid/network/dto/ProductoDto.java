package com.example.loginandroid.network.dto;

import com.google.gson.annotations.SerializedName;

/** Producto tal como lo entrega productos.php. */
public final class ProductoDto {
    private long id;
    private String nombre;
    private String descripcion;
    private String categoria;
    private double precio;
    private int stock;

    @SerializedName("imagen_url")
    private String imagenUrl;

    public long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getCategoria() {
        return categoria;
    }

    public double getPrecio() {
        return precio;
    }

    public int getStock() {
        return stock;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    boolean isValid() {
        return id > 0
                && nombre != null
                && descripcion != null
                && categoria != null
                && precio >= 0
                && stock >= 0
                && imagenUrl != null;
    }
}
