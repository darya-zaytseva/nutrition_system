package com.example.nutrition_system;
class PlannedFoodItem {
    private Product product;
    private double quantity; // в граммах

    public PlannedFoodItem(Product product, double quantity) {
        this.product = product;
        this.quantity = quantity;
    }
    public Product getProduct() {
        return product;
    }
    public double getQuantity() {
        return quantity;
    }
}