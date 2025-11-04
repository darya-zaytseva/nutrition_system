package com.example.nutrition_system;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public boolean addProduct(Product product) {
        String sql = "INSERT INTO products (name, category, calories, protein, fat, carbs) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, product.getName());
            stmt.setString(2, product.getCategory());
            stmt.setDouble(3, product.getCalories());
            stmt.setDouble(4, product.getProtein());
            stmt.setDouble(5, product.getFat());
            stmt.setDouble(6, product.getCarbs());
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    product.setId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Error adding product: " + e.getMessage());
        }
        return false;
    }

    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY name";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Product product = new Product();
                product.setId(rs.getInt("id"));
                product.setName(rs.getString("name"));
                product.setCategory(rs.getString("category"));
                product.setCalories(rs.getDouble("calories"));
                product.setProtein(rs.getDouble("protein"));
                product.setFat(rs.getDouble("fat"));
                product.setCarbs(rs.getDouble("carbs"));
                products.add(product);
            }
        } catch (SQLException e) {
            System.out.println("Error getting products: " + e.getMessage());
        }
        return products;
    }

    // 🎯 ИСПРАВЛЕННЫЙ ПОИСК - работает с русскими буквами
    public List<Product> searchProducts(String searchTerm) {
        List<Product> products = new ArrayList<>();

        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllProducts();
        }

        String trimmedTerm = searchTerm.trim();

        // 🔍 ПРОСТОЙ И РАБОЧИЙ ПОИСК
        String sql = "SELECT * FROM products WHERE " +
                "name COLLATE NOCASE LIKE ? OR " +      // Регистронезависимый поиск по имени
                "category COLLATE NOCASE LIKE ? " +     // Регистронезависимый поиск по категории
                "ORDER BY name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String likePattern = "%" + trimmedTerm + "%";
            stmt.setString(1, likePattern);
            stmt.setString(2, likePattern);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Product product = new Product();
                product.setId(rs.getInt("id"));
                product.setName(rs.getString("name"));
                product.setCategory(rs.getString("category"));
                product.setCalories(rs.getDouble("calories"));
                product.setProtein(rs.getDouble("protein"));
                product.setFat(rs.getDouble("fat"));
                product.setCarbs(rs.getDouble("carbs"));
                products.add(product);
            }

            System.out.println("Поиск '" + trimmedTerm + "': найдено " + products.size() + " продуктов");

        } catch (SQLException e) {
            System.out.println("Error searching products: " + e.getMessage());
        }
        return products;
    }

    // 🔍 АЛЬТЕРНАТИВНЫЙ ВАРИАНТ - если COLLATE NOCASE не работает
    public List<Product> searchProductsAlternative(String searchTerm) {
        List<Product> products = new ArrayList<>();

        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllProducts();
        }

        String trimmedTerm = searchTerm.trim().toLowerCase();

        // Получаем все продукты и фильтруем в Java
        List<Product> allProducts = getAllProducts();

        for (Product product : allProducts) {
            if (product.getName().toLowerCase().contains(trimmedTerm) ||
                    product.getCategory().toLowerCase().contains(trimmedTerm)) {
                products.add(product);
            }
        }

        System.out.println("Альтернативный поиск '" + trimmedTerm + "': найдено " + products.size() + " продуктов");
        return products;
    }

    public List<Product> searchProductsByCategory(String category) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE category COLLATE NOCASE = ? ORDER BY name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, category);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Product product = new Product();
                product.setId(rs.getInt("id"));
                product.setName(rs.getString("name"));
                product.setCategory(rs.getString("category"));
                product.setCalories(rs.getDouble("calories"));
                product.setProtein(rs.getDouble("protein"));
                product.setFat(rs.getDouble("fat"));
                product.setCarbs(rs.getDouble("carbs"));
                products.add(product);
            }
        } catch (SQLException e) {
            System.out.println("Error searching products by category: " + e.getMessage());
        }
        return products;
    }

    public Product getProductById(int id) {
        String sql = "SELECT * FROM products WHERE id = ?";
        Product product = null;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                product = new Product();
                product.setId(rs.getInt("id"));
                product.setName(rs.getString("name"));
                product.setCategory(rs.getString("category"));
                product.setCalories(rs.getDouble("calories"));
                product.setProtein(rs.getDouble("protein"));
                product.setFat(rs.getDouble("fat"));
                product.setCarbs(rs.getDouble("carbs"));
            }
        } catch (SQLException e) {
            System.out.println("Error getting product by ID: " + e.getMessage());
        }
        return product;
    }
}