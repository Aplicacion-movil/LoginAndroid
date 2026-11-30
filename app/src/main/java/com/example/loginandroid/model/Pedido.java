package com.example.loginandroid.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Datos necesarios para confirmar un pedido. */
public final class Pedido {
    private final Long id;
    private final String clienteNombre;
    private final String direccion;
    private final List<ItemCarrito> items;

    public Pedido(String clienteNombre, String direccion, List<ItemCarrito> items) {
        this(null, clienteNombre, direccion, items);
    }

    public Pedido(Long id, String clienteNombre, String direccion, List<ItemCarrito> items) {
        this.id = id;
        this.clienteNombre = clienteNombre;
        this.direccion = direccion;
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
    }

    public Long getId() {
        return id;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public List<ItemCarrito> getItems() {
        return items;
    }

    private BigDecimal calcularBase() {
        BigDecimal base = BigDecimal.ZERO;
        for (ItemCarrito item : items) {
            BigDecimal precio = BigDecimal.valueOf(item.getProducto().getPrecio())
                    .setScale(2, RoundingMode.HALF_UP);
            base = base.add(precio.multiply(BigDecimal.valueOf(item.getCantidad())));
        }
        return base;
    }

    public double getBase() {
        return calcularBase().doubleValue();
    }

    public double getIva() {
        return calcularBase().movePointLeft(1).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public double getTotal() {
        BigDecimal base = calcularBase();
        return base.add(base.movePointLeft(1).setScale(2, RoundingMode.HALF_UP)).doubleValue();
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Pedido)) {
            return false;
        }
        Pedido pedido = (Pedido) object;
        return Objects.equals(id, pedido.id)
                && Objects.equals(clienteNombre, pedido.clienteNombre)
                && Objects.equals(direccion, pedido.direccion)
                && Objects.equals(items, pedido.items);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, clienteNombre, direccion, items);
    }
}
