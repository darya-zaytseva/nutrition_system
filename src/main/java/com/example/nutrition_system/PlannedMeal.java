package com.example.nutrition_system;
import java.util.ArrayList;
import java.util.List;
class PlannedMeal {
    private String mealTime; // "breakfast", "lunch" и т.д.
    private List<PlannedFoodItem> items = new ArrayList<>();
    public PlannedMeal(String mealTime) {
        this.mealTime = mealTime;
    }
    public void addItem(PlannedFoodItem item) {
        items.add(item);
    }
    public String getMealTime() {
        return mealTime;
    }
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("  ").append(mealTime.toUpperCase()).append(":\n");
        for (PlannedFoodItem item : items) {
            sb.append("    - ").append(item.getProduct().getName()).append(" (").append(item.getQuantity()).append("g)\n");
        }
        return sb.toString();
    }
}
