package com.example.loginandroid.model;

import java.util.Objects;

/** Producto disponible en el catálogo de FreshMarket. */
public class Producto {
    private long id;

    private long productID;

    private String name;

    private double price;

    private int quantity;

    private String image;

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

    public double getPrice() {return price;}

    public int getQuantity() {return quantity;}

    public String getImage() {return image;}

    @Override
    public int hashCode() {
        return Objects.hash(id, productID, name, price, quantity, image);
    }

    @Override
    public String toString() {
        return productID + " -> " + name + " - " + price + "€ (" + quantity + " ud.) " + image;
    }
}
