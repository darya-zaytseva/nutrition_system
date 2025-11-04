package com.example.nutrition_system;

import java.sql.*;

public class UserGoalsDAO {

    public NutritionCalculator.NutritionGoals getUserGoals(int userId) {
        String sql = "SELECT calories, protein, fat, carbs FROM user_goals WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                NutritionCalculator.NutritionGoals goals = new NutritionCalculator.NutritionGoals();
                goals.calories = rs.getDouble("calories");
                goals.protein = rs.getDouble("protein");
                goals.fat = rs.getDouble("fat");
                goals.carbs = rs.getDouble("carbs");
                return goals;
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении целей пользователя: " + e.getMessage());
        }
        return null;
    }

    public void saveUserGoals(int userId, NutritionCalculator.NutritionGoals goals) {
        // SQLite использует INSERT OR REPLACE вместо ON DUPLICATE KEY UPDATE
        String sql = "INSERT OR REPLACE INTO user_goals (user_id, calories, protein, fat, carbs) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setDouble(2, goals.calories);
            pstmt.setDouble(3, goals.protein);
            pstmt.setDouble(4, goals.fat);
            pstmt.setDouble(5, goals.carbs);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Ошибка при сохранении целей пользователя: " + e.getMessage());
        }
    }
}