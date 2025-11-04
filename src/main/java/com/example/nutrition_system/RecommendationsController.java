package com.example.nutrition_system;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import java.util.List;
public class RecommendationsController {
    @FXML private TextArea recommendationsArea;
    private MealEntryDAO mealEntryDAO = new MealEntryDAO();
    private ProductDAO productDAO = new ProductDAO();
    private UserGoalsDAO userGoalsDAO = new UserGoalsDAO();
    @FXML
    protected void loadRecommendations(ActionEvent event) {
        if (LoginController.currentUser == null) {
            recommendationsArea.setText("Ошибка: пользователь не авторизован.");
            return;
        }
        List<MealEntry> entries = mealEntryDAO.getTodaysEntries(LoginController.currentUser.getId());
        DailySummary summary = new DailySummary();
        // Получаем реальные цели пользователя
        summary.goals = getUsersNutritionGoals();
        for (MealEntry entry : entries) {
            var product = productDAO.getProductById(entry.getProductId());
            if (product != null) {
                summary.addProduct(product, entry.getQuantity());
            }
        }
        String recommendations = generateSmartRecommendations(summary);
        recommendationsArea.setText(recommendations);
    }
    private NutritionCalculator.NutritionGoals getUsersNutritionGoals() {
        if (LoginController.currentUser == null) {
            return getDefaultGoals();
        }
        try {
            NutritionCalculator.NutritionGoals goals = userGoalsDAO.getUserGoals(LoginController.currentUser.getId());
            if (goals != null) {
                return goals;
            }
        } catch (Exception e) {
            System.err.println("Не удалось загрузить цели пользователя: " + e.getMessage());
        }

        return getDefaultGoals();
    }
    private NutritionCalculator.NutritionGoals getDefaultGoals() {
        NutritionCalculator.NutritionGoals defaultGoals = new NutritionCalculator.NutritionGoals();
        defaultGoals.calories = 2000;
        defaultGoals.protein = 150;
        defaultGoals.fat = 70;
        defaultGoals.carbs = 250;
        return defaultGoals;
    }
    private String generateSmartRecommendations(DailySummary summary) {
        StringBuilder recommendations = new StringBuilder();
        recommendations.append("=== Ваши рекомендации на сегодня ===\n\n");
        if (summary.goals == null) {
            recommendations.append("Цели питания не установлены. Пожалуйста, воспользуйтесь калькулятором.\n");
            return recommendations.toString();
        }
        double caloriesConsumed = summary.totalCalories;
        double proteinConsumed = summary.totalProtein;
        double fatConsumed = summary.totalFat;
        double carbsConsumed = summary.totalCarbs;
        double caloriesGoal = summary.goals.calories;
        double proteinGoal = summary.goals.protein;
        double fatGoal = summary.goals.fat;
        double carbsGoal = summary.goals.carbs;
        // Анализ потребления калорий
        if (caloriesConsumed == 0) {
            recommendations.append("📝 Вы ещё не добавили приёмы пищи сегодня.\n");
            recommendations.append("Начните с питательного завтрака!\n\n");
        } else {
            double caloriePercentage = (caloriesConsumed / caloriesGoal) * 100;

            if (caloriePercentage < 50) {
                recommendations.append("✅ Вы хорошо контролируете калории.\n");
                recommendations.append("Можете добавить полезный перекус, если чувствуете голод.\n\n");
            } else if (caloriePercentage < 80) {
                recommendations.append("👍 Отличный баланс! Продолжайте в том же духе.\n\n");
            } else if (caloriePercentage < 100) {
                recommendations.append("⚠️ Приближаетесь к дневной норме.\n");
                recommendations.append("Следующие приёмы пищи сделайте более лёгкими.\n\n");
            } else {
                recommendations.append("🔴 Превышена дневная норма калорий.\n");
                recommendations.append("Рекомендуем лёгкий ужин и прогулку.\n\n");
            }
        }
        // Анализ макронутриентов
        recommendations.append("📊 Баланс нутриентов:\n");
        // Белки
        double proteinPercentage = proteinGoal > 0 ? (proteinConsumed / proteinGoal) * 100 : 0;
        if (proteinPercentage < 70) {
            recommendations.append("• Добавьте белковых продуктов: курицу, рыбу, творог\n");
        } else if (proteinPercentage > 130) {
            recommendations.append("• Белка достаточно, можно немного сократить\n");
        } else {
            recommendations.append("• Белки: хороший уровень ✓\n");
        }
        // Жиры
        double fatPercentage = fatGoal > 0 ? (fatConsumed / fatGoal) * 100 : 0;
        if (fatPercentage > 120) {
            recommendations.append("• Снизьте потребление жиров: меньше жареного и соусов\n");
        } else if (fatPercentage < 60) {
            recommendations.append("• Можно добавить полезные жиры: орехи, авокадо\n");
        } else {
            recommendations.append("• Жиры: сбалансированы ✓\n");
        }
        // Углеводы
        double carbsPercentage = carbsGoal > 0 ? (carbsConsumed / carbsGoal) * 100 : 0;
        if (carbsPercentage > 120) {
            recommendations.append("• Много углеводов: сократите сладости и хлеб\n");
        } else if (carbsPercentage < 60) {
            recommendations.append("• Мало углеводов: добавьте крупы и овощи\n");
        } else {
            recommendations.append("• Углеводы: в норме ✓\n");
        }
        // Общие советы
        recommendations.append("\n💡 Общие советы:\n");
        if (summary.totalProducts < 3) {
            recommendations.append("• Старайтесь есть разнообразнее\n");
            recommendations.append("• Добавьте больше овощей и фруктов\n");
        }
        if (caloriesConsumed > 0 && caloriesConsumed < 1000) {
            recommendations.append("• Сегодня вы ели слишком мало. Не забывайте о регулярном питании!\n");
        }
        // Прогресс
        recommendations.append("\n📈 Прогресс за день:\n");
        recommendations.append(String.format("• Калории: %.0f/%.0f ккал\n", caloriesConsumed, caloriesGoal));
        recommendations.append(String.format("• Белки: %.1f/%.1f г\n", proteinConsumed, proteinGoal));
        recommendations.append(String.format("• Жиры: %.1f/%.1f г\n", fatConsumed, fatGoal));
        recommendations.append(String.format("• Углеводы: %.1f/%.1f г\n", carbsConsumed, carbsGoal));
        return recommendations.toString();
    }
    @FXML
    public void initialize() {
        if (mealEntryDAO == null) {
            mealEntryDAO = new MealEntryDAO();
        }
        if (productDAO == null) {
            productDAO = new ProductDAO();
        }
        loadRecommendations(null);
    }
}