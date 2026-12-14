package com.example.loginandroid.network.dto;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Cuerpo JSON de POST crear_pedido.php. */
public final class CrearPedidoRequest {
    @SerializedName("cliente_nombre")
    private final String clienteNombre;

    private final String direccion;
    private final double total;
    private final List<LineaPedidoRequest> lineas;

    public CrearPedidoRequest(
            String clienteNombre,
            String direccion,
            double total,
            List<LineaPedidoRequest> lineas
    ) {
        this.clienteNombre = clienteNombre;
        this.direccion = direccion;
        this.total = total;
        this.lineas = new ArrayList<>(lineas);
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public double getTotal() {
        return total;
    }

    public List<LineaPedidoRequest> getLineas() {
        return Collections.unmodifiableList(lineas);
    }
}
