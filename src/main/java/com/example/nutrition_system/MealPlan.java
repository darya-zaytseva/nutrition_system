package com.example.nutrition_system;
import java.util.ArrayList;
import java.util.List;
public class MealPlan {
    private String name; // "Набор массы", "Сушка", "Поддержка"
    private List<PlannedMeal> meals = new ArrayList<>();
    public MealPlan(String name) {
        this.name = name;
    }
    public void addMeal(PlannedMeal meal) {
        meals.add(meal);
    }
    public List<PlannedMeal> getMeals() {
        return meals;
    }
    public String getName() {
        return name;
    }
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== План питания: ").append(name).append(" ===\n");
        for (PlannedMeal meal : meals) {
            sb.append(meal.toString()).append("\n");
        }
        return sb.toString();
    }
}