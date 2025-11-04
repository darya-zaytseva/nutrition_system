package com.example.nutrition_system;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class MealEntryDAO {

    public boolean addMealEntry(MealEntry entry) {
        String sql = "INSERT INTO meal_entries (user_id, product_id, quantity, meal_time) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, entry.getUserId());
            stmt.setInt(2, entry.getProductId());
            stmt.setDouble(3, entry.getQuantity());
            stmt.setString(4, entry.getMealTime());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    entry.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Error adding meal entry: " + e.getMessage());
        }
        return false;
    }

    public List<MealEntry> getTodaysEntries(int userId) {
        List<MealEntry> entries = new ArrayList<>();
        // SQLite использует DATE() для работы с датами
        String sql = "SELECT * FROM meal_entries WHERE user_id = ? AND DATE(consumed_at) = DATE('now') ORDER BY consumed_at";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                MealEntry entry = new MealEntry();
                entry.setId(rs.getInt("id"));
                entry.setUserId(rs.getInt("user_id"));
                entry.setProductId(rs.getInt("product_id"));
                entry.setQuantity(rs.getDouble("quantity"));
                entry.setMealTime(rs.getString("meal_time"));
                entry.setConsumedAt(rs.getTimestamp("consumed_at"));
                entries.add(entry);
            }
        } catch (SQLException e) {
            System.out.println("Error fetching today's entries: " + e.getMessage());
        }
        return entries;
    }
}