package com.example.loginandroid.network.dto;

import com.google.gson.annotations.SerializedName;

/** Línea incluida en la respuesta de historial_pedidos.php. */
public final class LineaPedidoDto {
    private long id;

    @SerializedName("producto_id")
    private long productoId;

    @SerializedName("producto_nombre")
    private String productoNombre;

    private int cantidad;

    @SerializedName("precio_unitario")
    private double precioUnitario;

    private double subtotal;

    @SerializedName("imagen_url")
    private String imagenUrl;

    public long getId() {
        return id;
    }

    public long getProductoId() {
        return productoId;
    }

    public String getProductoNombre() {
        return productoNombre;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    boolean isValid() {
        return id > 0
                && productoId > 0
                && productoNombre != null
                && cantidad > 0
                && precioUnitario >= 0
                && subtotal >= 0
                && imagenUrl != null;
    }
}
