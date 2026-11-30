package com.example.loginandroid.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Datos necesarios para confirmar un pedido. */
public final class Pedido {
    private final long orderID;
    private final String clientName;
    private final String address;
    private final List<Producto> items;

    public Pedido(long id, String clientName, String address, List<Producto> items) {
        this.orderID = id;
        this.clientName = clientName;
        this.address = address;
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
    }

    public long getId() {
        return orderID;
    }

    public String getClientName() {
        return clientName;
    }

    public String getDAddress() {
        return address;
    }

    public List<Producto> getItems() {
        return items;
    }

    public double getSize() {
        return items.size();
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
        return Objects.equals(orderID, pedido.orderID)
                && Objects.equals(clientName, pedido.clientName)
                && Objects.equals(address, pedido.address)
                && Objects.equals(items, pedido.items);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderID, clientName, address, items);
    }
}
