package com.example.nutrition_system;
import java.util.*;
public class MealPlanGenerator {
    public static MealPlan generatePlan(NutritionCalculator.NutritionGoals goals, List<Product> products) {
        MealPlan plan = new MealPlan("Индивидуальный план");
        Map<String, List<Product>> byCategory = new HashMap<>();
        for (Product p : products) {
            byCategory.computeIfAbsent(p.getCategory(), k -> new ArrayList<>()).add(p);
        }
        double[] distribution = {0.25, 0.35, 0.30, 0.10}; // завтрак, обед, ужин, перекус
        String[] mealTimes = {"завтрак", "обед", "ужин", "перекус"};
        for (int i = 0; i < mealTimes.length; i++) {
            PlannedMeal meal = new PlannedMeal(mealTimes[i]);
            double targetCalories = goals.calories * distribution[i];
            List<Product> candidates = new ArrayList<>();
            if (i == 0) { // Завтрак — крупы, молочные
                candidates.addAll(byCategory.getOrDefault("Крупы", new ArrayList<>()));
                candidates.addAll(byCategory.getOrDefault("Молочные", new ArrayList<>()));
            } else if (i == 1 || i == 2) { // Обед/ужин — мясо, рыба, овощи
                candidates.addAll(byCategory.getOrDefault("Мясо", new ArrayList<>()));
                candidates.addAll(byCategory.getOrDefault("Рыба", new ArrayList<>()));
                candidates.addAll(byCategory.getOrDefault("Овощи", new ArrayList<>()));
            } else { // Перекус — фрукты, орехи
                candidates.addAll(byCategory.getOrDefault("Фрукты", new ArrayList<>()));
                candidates.addAll(byCategory.getOrDefault("Орехи", new ArrayList<>()));
            }
            if (candidates.isEmpty()) candidates = products; // fallback
            Random rand = new Random();
            double currentCal = 0;
            Set<Integer> used = new HashSet<>();
            while (currentCal < targetCalories * 0.8 && used.size() < candidates.size()) {
                Product p = candidates.get(rand.nextInt(candidates.size()));
                if (used.contains(p.getId())) continue;
                double qty = 100 + rand.nextInt(100);
                double cal = p.getCalories() * (qty / 100.0);
                if (currentCal + cal > targetCalories * 1.2) {
                    qty = ((targetCalories - currentCal) / p.getCalories()) * 100;
                    if (qty < 30) break; // слишком мало — пропускаем
                }
                meal.addItem(new PlannedFoodItem(p, qty));
                currentCal += cal;
                used.add(p.getId());
            }
            plan.addMeal(meal);
        }
        return plan;
    }
}