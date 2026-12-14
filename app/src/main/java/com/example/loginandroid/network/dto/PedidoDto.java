package com.example.loginandroid.network.dto;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

/** Pedido incluido en el historial remoto. */
public final class PedidoDto {
    private long id;

    @SerializedName("cliente_nombre")
    private String clienteNombre;

    private String direccion;
    private double total;

    @SerializedName("fecha_pedido")
    private String fechaPedido;

    @SerializedName("numero_articulos")
    private int numeroArticulos;

    private List<LineaPedidoDto> lineas;

    public long getId() {
        return id;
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

    public String getFechaPedido() {
        return fechaPedido;
    }

    public int getNumeroArticulos() {
        return numeroArticulos;
    }

    public List<LineaPedidoDto> getLineas() {
        return lineas == null ? Collections.emptyList() : Collections.unmodifiableList(lineas);
    }

    boolean isValid() {
        if (id <= 0
                || clienteNombre == null
                || direccion == null
                || total < 0
                || fechaPedido == null
                || numeroArticulos < 0
                || lineas == null) {
            return false;
        }

        int countedItems = 0;
        for (LineaPedidoDto linea : lineas) {
            if (linea == null || !linea.isValid()) {
                return false;
            }
            countedItems += linea.getCantidad();
        }
        return numeroArticulos == countedItems;
    }
}
