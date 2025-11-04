package com.example.nutrition_system;
public class NutritionCalculator {
    public enum ActivityLevel {
        SEDENTARY(1.2),
        LIGHT(1.375),
        MODERATE(1.55),
        ACTIVE(1.725),
        VERY_ACTIVE(1.9);

        private final double multiplier;

        ActivityLevel(double multiplier) {
            this.multiplier = multiplier;
        }

        public double getMultiplier() {
            return multiplier;
        }
    }

    public enum Goal {
        LOSE_WEIGHT,
        MAINTAIN,
        GAIN_WEIGHT
    }

    public static double calculateBMR(double weight, double height, int age, boolean isMale) {
        if (isMale) {
            return 10 * weight + 6.25 * height - 5 * age + 5;
        } else {
            return 10 * weight + 6.25 * height - 5 * age - 161;
        }
    }

    public static double calculateTDEE(double bmr, ActivityLevel activityLevel) {
        return bmr * activityLevel.getMultiplier();
    }

    public static NutritionGoals calculateNutritionGoals(double tdee, Goal goal) {
        NutritionGoals goals = new NutritionGoals();

        // НОВОЕ: Проверка минимального количества калорий
        double minCalories = 1200;
        double adjustedTdee = Math.max(tdee, minCalories);

        switch (goal) {
            case LOSE_WEIGHT:
                goals.calories = Math.max(adjustedTdee - 500, minCalories);
                break;
            case GAIN_WEIGHT:
                goals.calories = adjustedTdee + 500;
                break;
            case MAINTAIN:
            default:
                goals.calories = adjustedTdee;
                break;
        }

        // НОВОЕ: Минимальные требования к макронутриентам
        goals.protein = Math.max(goals.calories * 0.3 / 4, 50);
        goals.fat = Math.max(goals.calories * 0.25 / 9, 30);
        goals.carbs = Math.max(goals.calories * 0.45 / 4, 100);

        return goals;
    }

    // НОВЫЙ МЕТОД: Расчет ИМТ
    public static double calculateBMI(double weight, double height) {
        if (height <= 0) {
            throw new IllegalArgumentException("Рост должен быть положительным числом");
        }
        double heightInMeters = height / 100.0;
        return weight / (heightInMeters * heightInMeters);
    }

    // НОВЫЙ МЕТОД: Интерпретация ИМТ
    public static String interpretBMI(double bmi) {
        if (bmi < 18.5) return "Недостаточный вес";
        else if (bmi < 25) return "Нормальный вес";
        else if (bmi < 30) return "Избыточный вес";
        else return "Ожирение";
    }

    public static class NutritionGoals {
        public double calories;
        public double protein;
        public double fat;
        public double carbs;

        @Override
        public String toString() {
            return String.format("Daily Goals: Calories: %.2f, Protein: %.2fг, Fat: %.2fг, Carbs: %.2fг",
                    calories, protein, fat, carbs);
        }
    }
}