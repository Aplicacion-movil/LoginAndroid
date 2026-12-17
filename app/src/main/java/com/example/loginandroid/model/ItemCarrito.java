package com.example.loginandroid.model;

/** Fila de SQLite con el precio y la cantidad que se enviarán al servidor. */
public final class ItemCarrito {
    private final long id;
    private final long productId;
    private final String name;
    private final double price;
    private final int quantity;
    private final String image;

    public ItemCarrito(long id, long productId, String name, double price, int quantity, String image) {
        this.id = id;
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.image = image;
    }

    public long getId() {
        return id;
    }

    public long getProductId() {
        return productId;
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
}
