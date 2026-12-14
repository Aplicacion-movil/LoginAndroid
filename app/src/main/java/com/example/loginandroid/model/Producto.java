package com.example.loginandroid.model;

import java.util.Objects;

/** Producto disponible en el catálogo de FreshMarket. */
public class Producto {
    private final long id;

    private final long productID;

    private final String name;

    private final double price;

    private final int quantity;

    private final String image;

    public Producto(long id, long productID, String name, double price, int quantity, String image) {
        this.id = id;
        this.productID = productID;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.image = image;
    }

    public long getId() {
        return id;
    }

    public long getProductId() {
        return productID;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getImage() {
        return image;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, productID, name, price, quantity, image);
    }

    @Override
    public String toString() {
        return productID + " -> " + name + " - " + price + "€ (" + quantity + " ud.) " + image;
    }
}