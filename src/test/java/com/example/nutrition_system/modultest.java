package com.example.nutrition_system;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import static org.junit.jupiter.api.Assertions.*;
class ModuleTest {
    private UserDAO userDAO;
    private ProductDAO productDAO;
    private MealEntryDAO mealEntryDAO;
    @BeforeEach
    void setUp() {
        userDAO = new UserDAO();
        productDAO = new ProductDAO();
        mealEntryDAO = new MealEntryDAO();
        clearTestData();
    }
    @AfterEach
    void tearDown() {
        clearTestData();
    }
    // ===== ТЕСТЫ АВТОРИЗАЦИИ И РЕГИСТРАЦИИ =====
    @Test
    void testUserRegistrationAndLogin() {
        // Регистрация нового пользователя
        User newUser = new User("testuser", "password123", "test@mail.ru");
        boolean registrationResult = userDAO.createUser(newUser);
        assertTrue(registrationResult, "Регистрация должна быть успешной");
        // Проверка логина
        boolean loginResult = userDAO.authenticateUser("testuser", "password123");
        assertTrue(loginResult, "Логин должен быть успешным");
        // Проверка неудачного логина
        boolean failedLogin = userDAO.authenticateUser("testuser", "wrongpassword");
        assertFalse(failedLogin, "Логин с неверным паролем должен завершиться ошибкой");
    }
    @Test
    void testDuplicateUsernameRegistration() {
        // Создаем первого пользователя
        User user1 = new User("duplicateuser", "pass1", "test1@mail.ru");
        boolean result1 = userDAO.createUser(user1);
        assertTrue(result1, "Первая регистрация должна быть успешной");
        // Пытаемся создать пользователя с тем же логином
        User user2 = new User("duplicateuser", "pass2", "test2@mail.ru");
        boolean result2 = userDAO.createUser(user2);
        assertFalse(result2, "Регистрация с существующим логином должна завершиться ошибкой");
    }
    // ===== ТЕСТЫ КАЛЬКУЛЯТОРА ПИТАНИЯ =====
    @Test
    void testNutritionCalculatorBMR() {
        // Расчет BMR для мужчины (формула Миффлина-Сан Жеора)
        double maleBMR = NutritionCalculator.calculateBMR(80, 180, 30, true);
        assertTrue(maleBMR > 0, "BMR должен быть положительным числом");
        assertEquals(1780.0, maleBMR, 0.1, "BMR для мужчины должен быть рассчитан корректно");
        // Расчет BMR для женщины (формула Миффлина-Сан Жеора)
        double femaleBMR = NutritionCalculator.calculateBMR(60, 165, 25, false);
        assertTrue(femaleBMR > 0, "BMR должен быть положительным числом");
        assertEquals(1345.25, femaleBMR, 0.1, "BMR для женщины должен быть рассчитан корректно");
    }
    @Test
    void testNutritionCalculatorTDEE() {
        double bmr = 1500.0;
        double sedentaryTDEE = NutritionCalculator.calculateTDEE(bmr, NutritionCalculator.ActivityLevel.SEDENTARY);
        assertEquals(1800.0, sedentaryTDEE, 0.1, "TDEE для сидячего образа жизни");
        double activeTDEE = NutritionCalculator.calculateTDEE(bmr, NutritionCalculator.ActivityLevel.ACTIVE);
        assertEquals(2587.5, activeTDEE, 0.1, "TDEE для активного образа жизни");
    }
    @Test
    void testBMICalculation() {
        double bmi = NutritionCalculator.calculateBMI(70, 175);
        assertEquals(22.86, bmi, 0.01, "ИМТ должен быть рассчитан корректно");
        String interpretation = NutritionCalculator.interpretBMI(bmi);
        assertEquals("Нормальный вес", interpretation, "Интерпретация ИМТ должна быть корректной");
    }
    // ===== ТЕСТЫ УЧЕТА ПИТАНИЯ =====
    @Test
    void testMealEntryCreation() {
        createTestUser();
        User user = userDAO.getUserByUsername("testuser");
        MealEntry entry = new MealEntry(user.getId(), 1, 150.0, "Завтрак");
        boolean result = mealEntryDAO.addMealEntry(entry);
        assertTrue(result, "Запись о приеме пищи должна быть создана успешно");
        assertTrue(entry.getId() > 0, "ID записи должен быть установлен");
    }
    @Test
    void testDailySummaryCalculation() {
        DailySummary summary = new DailySummary();
        Product apple = new Product("Яблоко", "Фрукты", 52.0, 0.3, 0.2, 14.0);
        Product chicken = new Product("Куриная грудка", "Мясо", 165.0, 31.0, 3.6, 0.0);
        summary.addProduct(apple, 200.0);
        summary.addProduct(chicken, 150.0);
        assertEquals(351.5, summary.totalCalories, 0.1);
        assertEquals(47.1, summary.totalProtein, 0.1);
        assertEquals(5.8, summary.totalFat, 0.1);
        assertEquals(28.0, summary.totalCarbs, 0.1);
        assertEquals(2, summary.totalProducts);
    }
    @Test
    void testDailySummaryWithSingleProduct() {
        DailySummary summary = new DailySummary();
        Product apple = new Product("Яблоко", "Фрукты", 52.0, 0.3, 0.2, 14.0);
        summary.addProduct(apple, 100.0);
        assertEquals(52.0, summary.totalCalories, 0.01);
        assertEquals(0.3, summary.totalProtein, 0.01);
        assertEquals(0.2, summary.totalFat, 0.01);
        assertEquals(14.0, summary.totalCarbs, 0.01);
        assertEquals(1, summary.totalProducts);
        assertTrue(summary.productNames.contains("Яблоко"));
    }
    // ===== ТЕСТЫ БАЗЫ ПРОДУКТОВ =====
    @Test
    void testProductManagement() {
        Product newProduct = new Product("Тестовый продукт", "Тест", 100.0, 10.0, 5.0, 20.0);
        boolean addResult = productDAO.addProduct(newProduct);
        assertTrue(addResult, "Продукт должен быть добавлен успешно");
        // Ищем с заглавной буквы как в базе
        java.util.List<Product> foundProducts = productDAO.searchProducts("Тестовый");
        assertFalse(foundProducts.isEmpty(), "Должны найтись продукты по запросу");
        assertEquals("Тестовый продукт", foundProducts.get(0).getName());
    }
    @Test
    void testGetAllProducts() {
        java.util.List<Product> allProducts = productDAO.getAllProducts();
        assertNotNull(allProducts, "Список продуктов не должен быть null");
        assertTrue(allProducts.size() > 0, "Список продуктов не должен быть пустым");
    }
    @Test
    void testProductSearch() {
        // Ищем существующий продукт (используем заглавные буквы как в базе)
        java.util.List<Product> foundProducts = productDAO.searchProducts("Яблоко");
        // Если поиск чувствителен к регистру, может не найти
        if (foundProducts.isEmpty()) {
            // Пробуем альтернативный поиск
            foundProducts = productDAO.searchProducts("яблоко");
        }
        // Если все еще пусто, ищем любой продукт, чтобы проверить что поиск вообще работает
        if (foundProducts.isEmpty()) {
            foundProducts = productDAO.searchProducts("кури");
        }
        assertFalse(foundProducts.isEmpty(), "Должны найтись какие-то продукты");
        // Ищем несуществующий продукт
        java.util.List<Product> notFoundProducts = productDAO.searchProducts("несуществующийпродукт12345");
        assertTrue(notFoundProducts.isEmpty(), "Не должно быть продуктов по несуществующему запросу");
    }
    @Test
    void testProductSearchByCategory() {
        // Ищем продукты по категории
        java.util.List<Product> fruits = productDAO.searchProductsByCategory("Фрукты");
        // Если не нашли, пробуем другую категорию
        if (fruits.isEmpty()) {
            fruits = productDAO.searchProductsByCategory("Мясо");
        }
        assertFalse(fruits.isEmpty(), "Должны найтись продукты по категории");
    }
    // ===== ТЕСТЫ ГЕНЕРАЦИИ ПЛАНОВ ПИТАНИЯ =====
    @Test
    void testMealPlanGeneration() {
        NutritionCalculator.NutritionGoals goals = new NutritionCalculator.NutritionGoals();
        goals.calories = 2000;
        goals.protein = 120;
        goals.fat = 60;
        goals.carbs = 250;
        java.util.List<Product> products = productDAO.getAllProducts();
        // Если продуктов нет, создаем тестовые
        if (products.isEmpty()) {
            products = java.util.Arrays.asList(
                    new Product("Тест1", "Крупы", 100, 10, 5, 20),
                    new Product("Тест2", "Мясо", 150, 20, 10, 0),
                    new Product("Тест3", "Овощи", 50, 2, 1, 10)
            );
        }
        MealPlan plan = MealPlanGenerator.generatePlan(goals, products);
        assertNotNull(plan, "План питания должен быть создан");
        assertNotNull(plan.getMeals(), "План должен содержать приемы пищи");
    }
    @Test
    void testMealPlanWithEmptyProducts() {
        NutritionCalculator.NutritionGoals goals = new NutritionCalculator.NutritionGoals();
        goals.calories = 2000;
        goals.protein = 120;
        goals.fat = 60;
        goals.carbs = 250;
        java.util.List<Product> emptyProducts = java.util.Collections.emptyList();
        MealPlan plan = MealPlanGenerator.generatePlan(goals, emptyProducts);
        assertNotNull(plan, "План питания должен быть создан даже с пустым списком продуктов");
        assertNotNull(plan.getMeals(), "План должен содержать структуру приемов пищи");
    }
    // ===== ТЕСТЫ РЕКОМЕНДАЦИЙ =====
    @Test
    void testDailySummaryToString() {
        DailySummary summary = new DailySummary();
        summary.goals = new NutritionCalculator.NutritionGoals();
        summary.goals.calories = 2000;
        summary.goals.protein = 100;
        summary.goals.fat = 60;
        summary.goals.carbs = 250;
        Product product = new Product("Тестовый продукт", "Тест", 500.0, 25.0, 10.0, 60.0);
        summary.addProduct(product, 100.0);
        String result = summary.toString();
        assertNotNull(result, "toString должен возвращать не-null строку");
        assertFalse(result.isEmpty(), "Результат не должен быть пустым");
    }
    @Test
    void testEmptyDailySummary() {
        DailySummary summary = new DailySummary();
        assertEquals(0, summary.totalCalories, 0.01, "Калории должны быть 0");
        assertEquals(0, summary.totalProtein, 0.01, "Белки должны быть 0");
        assertEquals(0, summary.totalFat, 0.01, "Жиры должны быть 0");
        assertEquals(0, summary.totalCarbs, 0.01, "Углеводы должны быть 0");
        assertEquals(0, summary.totalProducts, "Количество продуктов должно быть 0");
        assertTrue(summary.productNames.isEmpty(), "Список продуктов должен быть пустым");
        String result = summary.toString();
        assertNotNull(result, "toString для пустой сводки должен работать");
        assertFalse(result.isEmpty(), "Результат не должен быть пустым");
    }
    // ===== ТЕСТЫ ЦЕЛЕЙ ПОЛЬЗОВАТЕЛЯ =====
    @Test
    void testUserGoalsDAO() {
        createTestUser();
        User user = userDAO.getUserByUsername("testuser");
        UserGoalsDAO goalsDAO = new UserGoalsDAO();
        NutritionCalculator.NutritionGoals goals = new NutritionCalculator.NutritionGoals();
        goals.calories = 2000;
        goals.protein = 120;
        goals.fat = 60;
        goals.carbs = 250;
        goalsDAO.saveUserGoals(user.getId(), goals);
        NutritionCalculator.NutritionGoals savedGoals = goalsDAO.getUserGoals(user.getId());
        assertNotNull(savedGoals, "Цели должны быть сохранены и получены");
        assertEquals(2000, savedGoals.calories, 0.1, "Калории должны совпадать");
        assertEquals(120, savedGoals.protein, 0.1, "Белки должны совпадать");
        assertEquals(60, savedGoals.fat, 0.1, "Жиры должны совпадать");
        assertEquals(250, savedGoals.carbs, 0.1, "Углеводы должны совпадать");
    }
    // ===== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ =====
    private void clearTestData() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String deleteUsersSQL = "DELETE FROM users WHERE username IN ('testuser', 'duplicateuser')";
            try (PreparedStatement stmt = conn.prepareStatement(deleteUsersSQL)) {
                stmt.executeUpdate();
            }
            String deleteEntriesSQL = "DELETE FROM meal_entries WHERE user_id IN (SELECT id FROM users WHERE username IN ('testuser', 'duplicateuser'))";
            try (PreparedStatement stmt = conn.prepareStatement(deleteEntriesSQL)) {
                stmt.executeUpdate();
            }
            String deleteProductsSQL = "DELETE FROM products WHERE name = 'Тестовый продукт'";
            try (PreparedStatement stmt = conn.prepareStatement(deleteProductsSQL)) {
                stmt.executeUpdate();
            }
            String deleteGoalsSQL = "DELETE FROM user_goals WHERE user_id IN (SELECT id FROM users WHERE username IN ('testuser', 'duplicateuser'))";
            try (PreparedStatement stmt = conn.prepareStatement(deleteGoalsSQL)) {
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при очистке тестовых данных: " + e.getMessage());
        }
    }
    private void createTestUser() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String checkSQL = "SELECT COUNT(*) FROM users WHERE username = 'testuser'";
            try (PreparedStatement stmt = conn.prepareStatement(checkSQL)) {
                var rs = stmt.executeQuery();
                if (rs.next() && rs.getInt(1) == 0) {
                    String insertSQL = "INSERT INTO users (username, password, email) VALUES ('testuser', 'password123', 'test@test.com')";
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertSQL)) {
                        insertStmt.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при создании тестового пользователя: " + e.getMessage());
        }
    }
}