package com.example.loginandroid.network.dto;

import java.util.Collections;
import java.util.List;

/** Respuesta de GET productos.php. */
public final class ProductosResponse {
    private String estado;
    private int total;
    private List<ProductoDto> productos;
    private String mensaje;

    public String getEstado() {
        return estado;
    }

    public int getTotal() {
        return total;
    }

    public List<ProductoDto> getProductos() {
        return productos == null ? Collections.emptyList() : Collections.unmodifiableList(productos);
    }

    public String getMensaje() {
        return mensaje;
    }

    public boolean isValid() {
        if (!"ok".equals(estado) || productos == null || total != productos.size()) {
            return false;
        }
        for (ProductoDto producto : productos) {
            if (producto == null || !producto.isValid()) {
                return false;
            }
        }
        return true;
    }
}
