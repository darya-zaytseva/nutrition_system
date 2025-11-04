package com.example.nutrition_system;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class CalculatorController {
    @FXML private TextField weightField, heightField, ageField;
    @FXML private RadioButton maleRadio, femaleRadio;
    @FXML private ComboBox<String> activityCombo, goalCombo;
    @FXML private TextArea resultArea;
    private ToggleGroup genderGroup;
    private UserGoalsDAO userGoalsDAO = new UserGoalsDAO();

    @FXML
    public void initialize() {
        genderGroup = new ToggleGroup();
        maleRadio.setToggleGroup(genderGroup);
        femaleRadio.setToggleGroup(genderGroup);
        maleRadio.setSelected(true);

        activityCombo.getItems().addAll("Сидячий", "Легкий", "Умеренный", "Активный", "Очень активный");
        activityCombo.setValue("Умеренный");

        goalCombo.getItems().addAll("Похудение", "Поддержание", "Набор массы");
        goalCombo.setValue("Поддержание");
    }

    @FXML
    protected void calculate(ActionEvent event) {
        try {
            if (weightField.getText().isEmpty() || heightField.getText().isEmpty() || ageField.getText().isEmpty()) {
                resultArea.setText("Ошибка: заполните все поля.");
                return;
            }

            double weight = Double.parseDouble(weightField.getText());
            double height = Double.parseDouble(heightField.getText());
            int age = Integer.parseInt(ageField.getText());

            if (weight <= 0 || height <= 0 || age <= 0) {
                resultArea.setText("Ошибка: данные должны быть положительными числами.");
                return;
            }

            RadioButton selectedRadio = (RadioButton) genderGroup.getSelectedToggle();
            if (selectedRadio == null) {
                resultArea.setText("Ошибка: выберите пол.");
                return;
            }

            boolean isMale = selectedRadio == maleRadio;

            // РАСЧЕТ ИМТ
            double bmi = NutritionCalculator.calculateBMI(weight, height);
            String bmiInterpretation = NutritionCalculator.interpretBMI(bmi);

            NutritionCalculator.ActivityLevel activityLevel = getActivityLevel(activityCombo.getValue());
            NutritionCalculator.Goal goal = getGoal(goalCombo.getValue());

            double bmr = NutritionCalculator.calculateBMR(weight, height, age, isMale);
            double tdee = NutritionCalculator.calculateTDEE(bmr, activityLevel);
            NutritionCalculator.NutritionGoals goals = NutritionCalculator.calculateNutritionGoals(tdee, goal);

            // СОХРАНЕНИЕ ЦЕЛЕЙ ПОЛЬЗОВАТЕЛЯ
            if (LoginController.currentUser != null) {
                userGoalsDAO.saveUserGoals(LoginController.currentUser.getId(), goals);
            }

            // ОБНОВЛЕННЫЙ ВЫВОД С ИМТ
            resultArea.setText(String.format(
                    "Результаты расчета:\n\n" +
                            "Индекс массы тела (ИМТ): %.1f (%s)\n" +
                            "Базовый метаболизм (BMR): %.2f ккал\n" +
                            "Общий расход энергии (TDEE): %.2f ккал\n\n" +
                            "Рекомендуемые цели:\n" +
                            "• Калории: %.2f ккал/день\n" +
                            "• Белки: %.2f г/день\n" +
                            "• Жиры: %.2f г/день\n" +
                            "• Углеводы: %.2f г/день\n\n" +
                            "ℹ️  Гарантированы минимальные безопасные уровни питательных веществ\n" +
                            "✅ Цели сохранены для рекомендаций!",
                    bmi, bmiInterpretation, bmr, tdee,
                    goals.calories, goals.protein, goals.fat, goals.carbs
            ));

        } catch (NumberFormatException e) {
            resultArea.setText("Ошибка: введите корректные числовые значения.");
        } catch (IllegalArgumentException e) {
            resultArea.setText("Ошибка: " + e.getMessage());
        } catch (Exception e) {
            resultArea.setText("Ошибка: проверьте введённые данные.\n" + e.getMessage());
        }
    }

    private NutritionCalculator.ActivityLevel getActivityLevel(String s) {
        return switch (s) {
            case "Сидячий" -> NutritionCalculator.ActivityLevel.SEDENTARY;
            case "Легкий" -> NutritionCalculator.ActivityLevel.LIGHT;
            case "Активный" -> NutritionCalculator.ActivityLevel.ACTIVE;
            case "Очень активный" -> NutritionCalculator.ActivityLevel.VERY_ACTIVE;
            default -> NutritionCalculator.ActivityLevel.MODERATE;
        };
    }

    private NutritionCalculator.Goal getGoal(String s) {
        return switch (s) {
            case "Похудение" -> NutritionCalculator.Goal.LOSE_WEIGHT;
            case "Набор массы" -> NutritionCalculator.Goal.GAIN_WEIGHT;
            default -> NutritionCalculator.Goal.MAINTAIN;
        };
    }
}