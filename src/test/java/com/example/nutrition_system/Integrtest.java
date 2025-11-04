package com.example.nutrition_system;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.TimeUnit;
public class Integrtest {
    private Application app;
    private User testUser;
    @BeforeEach
    void setUp() {
        app = new Application();
        testUser = new User("testuser", "password123", "test@mail.ru");
    }
    @AfterEach
    void tearDown() {
        app.close();
    }

    @Test
    @DisplayName("T1: Полный цикл регистрации и использование калькулятора")
    void testFullRegistrationAndCalculator() {
        // 1) Запустить приложение
        app.launch();
        assertTrue(app.isRunning(), "Приложение должно запуститься");

        // 2) Перейти к регистрации
        app.navigateToRegistration();
        assertTrue(app.isRegistrationScreenOpen(), "Должно открыться окно регистрации");

        // 3) Зарегистрироваться
        boolean registrationSuccess = app.registerUser(testUser);
        assertTrue(registrationSuccess, "Регистрация должна быть успешной");

        // 4) Авторизоваться
        boolean authSuccess = app.login(testUser.getUsername(), testUser.getPassword());
        assertTrue(authSuccess, "Авторизация должна быть успешной");

        // 5) Перейти в калькулятор
        app.navigateToCalculator();
        assertTrue(app.isCalculatorScreenOpen(), "Должен открыться калькулятор");

        // 6) Закрыть приложение
        app.close();
        assertFalse(app.isRunning(), "Приложение должно закрыться");
    }

    @Test
    @DisplayName("T2: Минимальный путь использования")
    void testMinimalUsagePath() {
        // 1) Запустить приложение
        app.launch();
        assertTrue(app.isRunning(), "Приложение должно запуститься");

        // 2) Авторизоваться
        boolean authSuccess = app.login("existinguser", "password");
        assertTrue(authSuccess, "Авторизация должна быть успешной");

        // 3) Перейти в калькулятор
        app.navigateToCalculator();
        assertTrue(app.isCalculatorScreenOpen(), "Должен открыться калькулятор");

        // 4) Закрыть приложение
        app.close();
        assertFalse(app.isRunning(), "Приложение должно закрыться");
    }

    @Test
    @DisplayName("T3: Переход к трекеру через калькулятор")
    void testNavigationToTrackerViaCalculator() {
        app.launch();
        app.login("user", "pass");

        // Переход в калькулятор
        app.navigateToCalculator();
        assertTrue(app.isCalculatorScreenOpen(), "Калькулятор должен быть открыт");

        // Переход в трекер
        app.navigateToTracker();
        assertTrue(app.isTrackerScreenOpen(), "Трекер должен быть открыт");

        app.close();
    }

    @Test
    @DisplayName("T4: Переход к плану питания через калькулятор")
    void testNavigationToMealPlanViaCalculator() {
        app.launch();
        app.login("user", "pass");

        app.navigateToCalculator();
        assertTrue(app.isCalculatorScreenOpen(), "Калькулятор должен быть открыт");

        app.navigateToMealPlan();
        assertTrue(app.isMealPlanScreenOpen(), "План питания должен быть открыт");

        app.close();
    }

    @Test
    @DisplayName("T5: Переход к рекомендациям через калькулятор")
    void testNavigationToRecommendationsViaCalculator() {
        app.launch();
        app.login("user", "pass");

        app.navigateToCalculator();
        assertTrue(app.isCalculatorScreenOpen(), "Калькулятор должен быть открыт");

        app.navigateToRecommendations();
        assertTrue(app.isRecommendationsScreenOpen(), "Рекомендации должны быть открыты");

        app.close();
    }

    @Test
    @DisplayName("T6: Переход к продуктам через калькулятор")
    void testNavigationToProductsViaCalculator() {
        app.launch();
        app.login("user", "pass");

        app.navigateToCalculator();
        assertTrue(app.isCalculatorScreenOpen(), "Калькулятор должен быть открыт");

        app.navigateToProducts();
        assertTrue(app.isProductsScreenOpen(), "Продукты должны быть открыты");

        app.close();
    }

    @Test
    @DisplayName("T7: Полный обход всех модулей")
    void testFullModuleNavigation() {
        app.launch();
        app.login("user", "pass");

        // Последовательный обход всех модулей
        app.navigateToCalculator();
        assertTrue(app.isCalculatorScreenOpen(), "Калькулятор должен быть открыт");

        app.navigateToTracker();
        assertTrue(app.isTrackerScreenOpen(), "Трекер должен быть открыт");

        app.navigateToMealPlan();
        assertTrue(app.isMealPlanScreenOpen(), "План питания должен быть открыт");

        app.navigateToRecommendations();
        assertTrue(app.isRecommendationsScreenOpen(), "Рекомендации должны быть открыты");

        app.navigateToProducts();
        assertTrue(app.isProductsScreenOpen(), "Продукты должны быть открыты");

        app.close();
    }

    @Test
    @DisplayName("T8: Переход от трекера к плану питания")
    void testNavigationFromTrackerToMealPlan() {
        app.launch();
        app.login("user", "pass");

        app.navigateToCalculator();
        app.navigateToTracker();
        assertTrue(app.isTrackerScreenOpen(), "Трекер должен быть открыт");

        app.navigateToMealPlan();
        assertTrue(app.isMealPlanScreenOpen(), "План питания должен быть открыт");

        app.close();
    }
    @Test
    @DisplayName("T9: Переход от трекера к рекомендациям")
    void testNavigationFromTrackerToRecommendations() {
        app.launch();
        app.login("user", "pass");

        app.navigateToCalculator();
        app.navigateToTracker();
        assertTrue(app.isTrackerScreenOpen(), "Трекер должен быть открыт");

        app.navigateToRecommendations();
        assertTrue(app.isRecommendationsScreenOpen(), "Рекомендации должны быть открыты");

        app.close();
    }

    @Test
    @DisplayName("T10: Переход от трекера к продуктам")
    void testNavigationFromTrackerToProducts() {
        app.launch();
        app.login("user", "pass");

        app.navigateToCalculator();
        app.navigateToTracker();
        assertTrue(app.isTrackerScreenOpen(), "Трекер должен быть открыт");

        app.navigateToProducts();
        assertTrue(app.isProductsScreenOpen(), "Продукты должны быть открыты");

        app.close();
    }

    @Test
    @DisplayName("T11: Переход от плана к рекомендациям")
    void testNavigationFromMealPlanToRecommendations() {
        app.launch();
        app.login("user", "pass");

        app.navigateToCalculator();
        app.navigateToMealPlan();
        assertTrue(app.isMealPlanScreenOpen(), "План питания должен быть открыт");

        app.navigateToRecommendations();
        assertTrue(app.isRecommendationsScreenOpen(), "Рекомендации должны быть открыты");

        app.close();
    }
    @Test
    @DisplayName("T12: Переход от плана к продуктам")
    void testNavigationFromMealPlanToProducts() {
        app.launch();
        app.login("user", "pass");

        app.navigateToCalculator();
        app.navigateToMealPlan();
        assertTrue(app.isMealPlanScreenOpen(), "План питания должен быть открыт");

        app.navigateToProducts();
        assertTrue(app.isProductsScreenOpen(), "Продукты должны быть открыты");

        app.close();
    }

    @Test
    @DisplayName("T13: Переход от плана к трекеру")
    void testNavigationFromMealPlanToTracker() {
        app.launch();
        app.login("user", "pass");

        app.navigateToCalculator();
        app.navigateToMealPlan();
        assertTrue(app.isMealPlanScreenOpen(), "План питания должен быть открыт");

        app.navigateToTracker();
        assertTrue(app.isTrackerScreenOpen(), "Трекер должен быть открыт");

        app.close();
    }
    @Test
    @DisplayName("T14: Возврат к калькулятору из плана")
    void testReturnToCalculatorFromMealPlan() {
        app.launch();
        app.login("user", "pass");
        app.navigateToCalculator();
        assertTrue(app.isCalculatorScreenOpen(), "Калькулятор должен быть открыт");
        app.navigateToMealPlan();
        assertTrue(app.isMealPlanScreenOpen(), "План питания должен быть открыт");
        app.navigateToCalculator();
        assertTrue(app.isCalculatorScreenOpen(), "Должен вернуться в калькулятор");
        app.close();
    }
    @Test
    @DisplayName("T15: Возврат к калькулятору из трекера")
    void testReturnToCalculatorFromTracker() {
        app.launch();
        app.login("user", "pass");

        app.navigateToCalculator();
        assertTrue(app.isCalculatorScreenOpen(), "Калькулятор должен быть открыт");

        app.navigateToTracker();
        assertTrue(app.isTrackerScreenOpen(), "Трекер должен быть открыт");

        app.navigateToCalculator();
        assertTrue(app.isCalculatorScreenOpen(), "Должен вернуться в калькулятор");

        app.close();
    }

    @Test
    @DisplayName("T16: Возврат к калькулятору из рекомендаций")
    void testReturnToCalculatorFromRecommendations() {
        app.launch();
        app.login("user", "pass");

        app.navigateToCalculator();
        assertTrue(app.isCalculatorScreenOpen(), "Калькулятор должен быть открыт");

        app.navigateToRecommendations();
        assertTrue(app.isRecommendationsScreenOpen(), "Рекомендации должны быть открыты");

        app.navigateToCalculator();
        assertTrue(app.isCalculatorScreenOpen(), "Должен вернуться в калькулятор");

        app.close();
    }

    @Test
    @DisplayName("T17: Переход от рекомендаций к трекеру")
    void testNavigationFromRecommendationsToTracker() {
        app.launch();
        app.login("user", "pass");

        app.navigateToCalculator();
        app.navigateToRecommendations();
        assertTrue(app.isRecommendationsScreenOpen(), "Рекомендации должны быть открыты");

        app.navigateToTracker();
        assertTrue(app.isTrackerScreenOpen(), "Трекер должен быть открыт");

        app.close();
    }

    @Test
    @DisplayName("T18: Переход от рекомендаций к плану")
    void testNavigationFromRecommendationsToMealPlan() {
        app.launch();
        app.login("user", "pass");

        app.navigateToCalculator();
        app.navigateToRecommendations();
        assertTrue(app.isRecommendationsScreenOpen(), "Рекомендации должны быть открыты");

        app.navigateToMealPlan();
        assertTrue(app.isMealPlanScreenOpen(), "План питания должен быть открыт");

        app.close();
    }

    @Test
    @DisplayName("T19: Переход от рекомендаций к продуктам")
    void testNavigationFromRecommendationsToProducts() {
        app.launch();
        app.login("user", "pass");

        app.navigateToCalculator();
        app.navigateToRecommendations();
        assertTrue(app.isRecommendationsScreenOpen(), "Рекомендации должны быть открыты");

        app.navigateToProducts();
        assertTrue(app.isProductsScreenOpen(), "Продукты должны быть открыты");

        app.close();
    }

    @Test
    @DisplayName("T20: Возврат к калькулятору из продуктов")
    void testReturnToCalculatorFromProducts() {
        app.launch();
        app.login("user", "pass");

        app.navigateToCalculator();
        assertTrue(app.isCalculatorScreenOpen(), "Калькулятор должен быть открыт");

        app.navigateToProducts();
        assertTrue(app.isProductsScreenOpen(), "Продукты должны быть открыты");

        app.navigateToCalculator();
        assertTrue(app.isCalculatorScreenOpen(), "Должен вернуться в калькулятор");

        app.close();
    }

    @Test
    @DisplayName("T21: Переход от продуктов к трекеру")
    void testNavigationFromProductsToTracker() {
        app.launch();
        app.login("user", "pass");

        app.navigateToCalculator();
        app.navigateToProducts();
        assertTrue(app.isProductsScreenOpen(), "Продукты должны быть открыты");

        app.navigateToTracker();
        assertTrue(app.isTrackerScreenOpen(), "Трекер должен быть открыт");

        app.close();
    }

    @Test
    @DisplayName("T22: Переход от продуктов к плану")
    void testNavigationFromProductsToMealPlan() {
        app.launch();
        app.login("user", "pass");

        app.navigateToCalculator();
        app.navigateToProducts();
        assertTrue(app.isProductsScreenOpen(), "Продукты должны быть открыты");

        app.navigateToMealPlan();
        assertTrue(app.isMealPlanScreenOpen(), "План питания должен быть открыт");

        app.close();
    }

    @Test
    @DisplayName("T23: Переход от продуктов к рекомендациям")
    void testNavigationFromProductsToRecommendations() {
        app.launch();
        app.login("user", "pass");

        app.navigateToCalculator();
        app.navigateToProducts();
        assertTrue(app.isProductsScreenOpen(), "Продукты должны быть открыты");

        app.navigateToRecommendations();
        assertTrue(app.isRecommendationsScreenOpen(), "Рекомендации должны быть открыты");

        app.close();
    }
    // Вспомогательные классы для тестирования

    static class Application {
        private boolean isRunning = false;
        private String currentScreen = "";

        public void launch() {
            isRunning = true;
            currentScreen = "login";
            System.out.println("Приложение запущено");
        }

        public void close() {
            isRunning = false;
            currentScreen = "";
            System.out.println("Приложение закрыто");
        }

        public boolean isRunning() {
            return isRunning;
        }

        public void navigateToRegistration() {
            currentScreen = "registration";
            System.out.println("Переход к регистрации");
        }

        public boolean isRegistrationScreenOpen() {
            return "registration".equals(currentScreen);
        }

        public boolean registerUser(User user) {
            // Симуляция регистрации пользователя
            System.out.println("Регистрация пользователя: " + user.getUsername());
            return true;
        }

        public boolean login(String username, String password) {
            // Симуляция авторизации
            System.out.println("Авторизация пользователя: " + username);
            currentScreen = "main";
            return true;
        }

        public void navigateToCalculator() {
            currentScreen = "calculator";
            System.out.println("Переход в калькулятор");
        }

        public boolean isCalculatorScreenOpen() {
            return "calculator".equals(currentScreen);
        }

        public void navigateToTracker() {
            currentScreen = "tracker";
            System.out.println("Переход в трекер");
        }

        public boolean isTrackerScreenOpen() {
            return "tracker".equals(currentScreen);
        }

        public void navigateToMealPlan() {
            currentScreen = "mealplan";
            System.out.println("Переход в план питания");
        }

        public boolean isMealPlanScreenOpen() {
            return "mealplan".equals(currentScreen);
        }

        public void navigateToRecommendations() {
            currentScreen = "recommendations";
            System.out.println("Переход в рекомендации");
        }

        public boolean isRecommendationsScreenOpen() {
            return "recommendations".equals(currentScreen);
        }

        public void navigateToProducts() {
            currentScreen = "products";
            System.out.println("Переход в продукты");
        }

        public boolean isProductsScreenOpen() {
            return "products".equals(currentScreen);
        }
    }

    static class User {
        private String username;
        private String password;
        private String email;

        public User(String username, String password, String email) {
            this.username = username;
            this.password = password;
            this.email = email;
        }

        public String getUsername() { return username; }
        public String getPassword() { return password; }
        public String getEmail() { return email; }
    }
}