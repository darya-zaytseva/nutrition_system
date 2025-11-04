package com.example.nutrition_system;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import java.util.List;
public class MealPlanController {
    @FXML private TextArea planArea;
    private ProductDAO productDAO = new ProductDAO();
    public void setProductDAO(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }
    @FXML
    protected void generatePlan(ActionEvent event) {
        if (productDAO == null) {
            productDAO = new ProductDAO();
        }
        NutritionCalculator.NutritionGoals goals = new NutritionCalculator.NutritionGoals();
        goals.calories = 2000;
        goals.protein = 120;
        goals.fat = 60;
        goals.carbs = 250;
        List<Product> products = productDAO.getAllProducts();
        if (products.isEmpty()) {
            planArea.setText("Нет продуктов в базе для генерации плана.");
            return;
        }
        MealPlan plan = com.example.nutrition_system.MealPlanGenerator.generatePlan(goals, products);
        planArea.setText(plan.toString());
    }
}