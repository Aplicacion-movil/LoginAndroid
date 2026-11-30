package com.example.loginandroid.model;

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

    public double getTotal() {
        double total = 0;
        for (ItemCarrito item : items) {
            total += item.getSubtotal();
        }
        return total;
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
