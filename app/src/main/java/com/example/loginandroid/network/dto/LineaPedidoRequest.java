package com.example.loginandroid.network.dto;

import com.google.gson.annotations.SerializedName;

/** Línea enviada a crear_pedido.php. */
public final class LineaPedidoRequest {
    @SerializedName("producto_id")
    private final long productoId;

    private final int cantidad;

    @SerializedName("precio_unitario")
    private final double precioUnitario;

    public LineaPedidoRequest(long productoId, int cantidad, double precioUnitario) {
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public long getProductoId() {
        return productoId;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }
}
