package com.example.loginandroid.network.dto;

import com.google.gson.annotations.SerializedName;

/** Respuesta HTTP 201 de crear_pedido.php. */
public final class CrearPedidoResponse {
    private String estado;
    private String mensaje;

    @SerializedName("pedido_id")
    private long pedidoId;

    private double total;

    public String getEstado() {
        return estado;
    }

    public String getMensaje() {
        return mensaje;
    }

    public long getPedidoId() {
        return pedidoId;
    }

    public double getTotal() {
        return total;
    }

    public boolean isValid() {
        return "ok".equals(estado) && mensaje != null && pedidoId > 0 && total >= 0;
    }
}
