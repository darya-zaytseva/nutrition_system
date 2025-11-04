package com.example.nutrition_system;
import java.util.ArrayList;
import java.util.List;
public class DailySummary {
    public double totalCalories;
    public double totalProtein;
    public double totalFat;
    public double totalCarbs;
    public int totalProducts; // ДОБАВЛЕНО: счетчик продуктов
    public List<String> productNames; // ДОБАВЛЕНО: список продуктов
    public NutritionCalculator.NutritionGoals goals;
    public DailySummary() {
        this.productNames = new ArrayList<>();
    }
    public void addProduct(Product product, double quantityInGrams) {
        double multiplier = quantityInGrams / 100.0;
        totalCalories += product.getCalories() * multiplier;
        totalProtein += product.getProtein() * multiplier;
        totalFat += product.getFat() * multiplier;
        totalCarbs += product.getCarbs() * multiplier;
        totalProducts++; // Увеличиваем счетчик
        productNames.add(product.getName()); // Сохраняем название продукта
    }
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Сегодняшний приём пищи ===\n");
        sb.append(String.format("Калории: %.2f / %.2f\n", totalCalories, goals != null ? goals.calories : 0));
        sb.append(String.format("Белки: %.2fг / %.2fг\n", totalProtein, goals != null ? goals.protein : 0));
        sb.append(String.format("Жиры: %.2fг / %.2fг\n", totalFat, goals != null ? goals.fat : 0));
        sb.append(String.format("Углеводы: %.2fг / %.2fг\n", totalCarbs, goals != null ? goals.carbs : 0));
        return sb.toString();
    }
}