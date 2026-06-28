package com.example.navigationview.models;

public class CartItem {

    private Product product;
    private int quantity;
    private int productId;

    public CartItem(int productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
        this.product = null;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
        if (product != null) {
            this.productId = product.getId();
        }
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getProductId() {
        return productId;
    }

    public double getSubtotal() {
        if (product != null) {
            return product.getPrice() * quantity;
        }
        return 0.0;
    }
}