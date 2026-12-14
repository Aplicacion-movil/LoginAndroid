package com.example.loginandroid.network.dto;

import java.util.Collections;
import java.util.List;

/** Respuesta de GET historial_pedidos.php. */
public final class HistorialPedidosResponse {
    private String estado;
    private int total;
    private List<PedidoDto> pedidos;
    private String mensaje;

    public String getEstado() {
        return estado;
    }

    public int getTotal() {
        return total;
    }

    public List<PedidoDto> getPedidos() {
        return pedidos == null ? Collections.emptyList() : Collections.unmodifiableList(pedidos);
    }

    public String getMensaje() {
        return mensaje;
    }

    public boolean isValid() {
        if (!"ok".equals(estado) || pedidos == null || total != pedidos.size()) {
            return false;
        }
        for (PedidoDto pedido : pedidos) {
            if (pedido == null || !pedido.isValid()) {
                return false;
            }
        }
        return true;
    }
}
