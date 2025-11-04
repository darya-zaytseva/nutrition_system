package com.example.nutrition_system;
public class Product {
    private int id;
    private String name;
    private String category;
    private double calories;
    private double protein;
    private double fat;
    private double carbs;
    public Product() {}
    public Product(String name, String category, double calories, double protein, double fat, double carbs) {
        this.name = name;
        this.category = category;
        this.calories = calories;
        this.protein = protein;
        this.fat = fat;
        this.carbs = carbs;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public double getCalories() { return calories; }
    public void setCalories(double calories) { this.calories = calories; }
    public double getProtein() { return protein; }
    public void setProtein(double protein) { this.protein = protein; }
    public double getFat() { return fat; }
    public void setFat(double fat) { this.fat = fat; }
    public double getCarbs() { return carbs; }
    public void setCarbs(double carbs) { this.carbs = carbs; }
    @Override
    public String toString() {
        return String.format("%s (Category: %s) - Calories: %.2f, Protein: %.2fг, Fat: %.2fг, Carbs: %.2fг", name, category, calories, protein, fat, carbs);
    }
}