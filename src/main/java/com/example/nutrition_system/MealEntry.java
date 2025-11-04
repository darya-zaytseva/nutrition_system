package com.example.nutrition_system;
public class MealEntry {
    private int id;
    private int userId;
    private int productId;
    private double quantity; // в граммах
    private String mealTime; // "breakfast", "lunch", "dinner", "snack"
    private java.sql.Timestamp consumedAt;
    public MealEntry() {}
    public MealEntry(int userId, int productId, double quantity, String mealTime) {
        this.userId = userId;
        this.productId = productId;
        this.quantity = quantity;
        this.mealTime = mealTime;
        this.consumedAt = new java.sql.Timestamp(System.currentTimeMillis());
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }
    public String getMealTime() { return mealTime; }
    public void setMealTime(String mealTime) { this.mealTime = mealTime; }
    public java.sql.Timestamp getConsumedAt() { return consumedAt; }
    public void setConsumedAt(java.sql.Timestamp consumedAt) { this.consumedAt = consumedAt; }
    @Override
    public String toString() {
        return "MealEntry{" +
                "id=" + id +
                ", userId=" + userId +
                ", productId=" + productId +
                ", quantity=" + quantity + "г" +
                ", mealTime='" + mealTime + '\'' +
                ", consumedAt=" + consumedAt +
                '}';
    }
}