package com.example.nutrition_system;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
public class DatabaseConnection {
    private static final String URL = "jdbc:sqlite:nutrition_system.db";
    public static Connection getConnection() {
        try {
            Connection connection = DriverManager.getConnection(URL);
            System.out.println("SQLite database connection established successfully!");
            // Автоматическое создание таблиц при первом подключении
            createTablesIfNotExist(connection);
            return connection;
        } catch (SQLException e) {
            System.out.println("SQLite database connection failed: " + e.getMessage());
            return null;
        }
    }
    private static void createTablesIfNotExist(Connection connection) {
        try {
            // Таблица пользователей
            String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "username TEXT UNIQUE NOT NULL, " +
                    "password TEXT NOT NULL, " +
                    "email TEXT" +
                    ")";
            // Таблица продуктов
            String createProductsTable = "CREATE TABLE IF NOT EXISTS products (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, " +
                    "category TEXT, " +
                    "calories REAL, " +
                    "protein REAL, " +
                    "fat REAL, " +
                    "carbs REAL" +
                    ")";
            // Таблица записей питания
            String createMealEntriesTable = "CREATE TABLE IF NOT EXISTS meal_entries (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "user_id INTEGER, " +
                    "product_id INTEGER, " +
                    "quantity REAL, " +
                    "meal_time TEXT, " +
                    "consumed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "FOREIGN KEY (user_id) REFERENCES users(id), " +
                    "FOREIGN KEY (product_id) REFERENCES products(id)" +
                    ")";
            // Таблица целей пользователя
            String createUserGoalsTable = "CREATE TABLE IF NOT EXISTS user_goals (" +
                    "user_id INTEGER PRIMARY KEY, " +
                    "calories REAL, " +
                    "protein REAL, " +
                    "fat REAL, " +
                    "carbs REAL, " +
                    "FOREIGN KEY (user_id) REFERENCES users(id)" +
                    ")";
            // Выполнение всех запросов
            connection.createStatement().execute(createUsersTable);
            connection.createStatement().execute(createProductsTable);
            connection.createStatement().execute(createMealEntriesTable);
            connection.createStatement().execute(createUserGoalsTable);
            // Добавление начальных данных продуктов
            insertInitialProducts(connection);
            System.out.println("Database tables created successfully!");
        } catch (SQLException e) {
            System.out.println("Error creating tables: " + e.getMessage());
        }
    }
    private static void insertInitialProducts(Connection connection) {
        try {
            // Проверяем, есть ли уже продукты
            ResultSet resultSet = connection.createStatement().executeQuery(
                    "SELECT COUNT(*) as count FROM products"
            );
            if (resultSet.getInt("count") == 0) {
                // Добавляем стартовый набор продуктов с напитками
                String insertProducts = "INSERT INTO products (name, category, calories, protein, fat, carbs) VALUES " +
                        "('Куриная грудка', 'Мясо', 165.0, 31.0, 3.6, 0.0), " +
                        "('Гречка', 'Крупы', 343.0, 13.0, 3.4, 72.0), " +
                        "('Яблоко', 'Фрукты', 52.0, 0.3, 0.2, 14.0), " +
                        "('Молоко 2.5%', 'Молочные', 52.0, 2.8, 2.5, 4.7), " +
                        "('Лосось', 'Рыба', 208.0, 20.0, 13.0, 0.0), " +
                        "('Брокколи', 'Овощи', 34.0, 2.8, 0.4, 7.0), " +
                        "('Яйцо куриное', 'Прочее', 155.0, 13.0, 11.0, 1.1), " +
                        "('Овсянка', 'Крупы', 389.0, 16.9, 6.9, 66.0), " +
                        "('Банан', 'Фрукты', 89.0, 1.1, 0.3, 23.0), " +
                        "('Творог 5%', 'Молочные', 121.0, 17.0, 5.0, 3.0), " +
                        "('Говядина', 'Мясо', 250.0, 26.0, 15.0, 0.0), " +
                        "('Морковь', 'Овощи', 41.0, 0.9, 0.2, 10.0), " +
                        "('Миндаль', 'Орехи', 575.0, 21.0, 49.0, 22.0), " +
                        "('Рис белый', 'Крупы', 130.0, 2.7, 0.3, 28.0), " +
                        "('Апельсин', 'Фрукты', 47.0, 0.9, 0.1, 12.0), " +
                        "('Вода питьевая', 'Напитки', 0.0, 0.0, 0.0, 0.0), " +
                        "('Чай черный без сахара', 'Напитки', 1.0, 0.0, 0.0, 0.2), " +
                        "('Кофе черный без сахара', 'Напитки', 2.0, 0.3, 0.0, 0.0), " +
                        "('Сок апельсиновый', 'Напитки', 45.0, 0.7, 0.2, 10.4), " +
                        "('Сок яблочный', 'Напитки', 46.0, 0.1, 0.1, 11.7), " +
                        "('Кола обычная', 'Напитки', 42.0, 0.0, 0.0, 10.6), " +
                        "('Кола Zero', 'Напитки', 0.0, 0.0, 0.0, 0.0), " +
                        "('Лимонад', 'Напитки', 41.0, 0.0, 0.0, 10.3), " +
                        "('Компот яблочный', 'Напитки', 35.0, 0.2, 0.0, 8.9), " +
                        "('Морс клюквенный', 'Напитки', 40.0, 0.1, 0.0, 10.1), " +
                        "('Какао на молоке', 'Напитки', 89.0, 3.2, 3.8, 10.7), " +
                        "('Горячий шоколад', 'Напитки', 77.0, 2.7, 2.3, 12.3), " +
                        "('Смузи ягодный', 'Напитки', 55.0, 1.2, 0.3, 12.5), " +
                        "('Протеиновый коктейль', 'Напитки', 120.0, 25.0, 2.0, 5.0), " +
                        "('Молочный коктейль', 'Напитки', 150.0, 4.5, 5.5, 22.0), " +
                        "('Пиво светлое', 'Напитки', 42.0, 0.5, 0.0, 3.5), " +
                        "('Вино красное сухое', 'Напитки', 68.0, 0.1, 0.0, 0.6), " +
                        "('Вино белое сухое', 'Напитки', 66.0, 0.1, 0.0, 0.6), " +
                        "('Вода газированная', 'Напитки', 0.0, 0.0, 0.0, 0.0), " +
                        "('Энергетический напиток', 'Напитки', 49.0, 0.0, 0.0, 12.3)";
                connection.createStatement().execute(insertProducts);
                System.out.println("Initial products with drinks inserted successfully!");
            }
        } catch (SQLException e) {
            System.out.println("Error inserting initial products: " + e.getMessage());
        }
    }
}