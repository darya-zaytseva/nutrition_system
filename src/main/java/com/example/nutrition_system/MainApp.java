package com.example.nutrition_system;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;
public class MainApp extends Application {
    // Коэффициенты для размеров окон (процент от экрана)
    private static final double LOGIN_SIZE_RATIO = 0.75;        // 75% экрана
    private static final double REGISTRATION_SIZE_RATIO = 0.75; // 75% экрана
    private static final double DASHBOARD_SIZE_RATIO = 0.9;     // 90% экрана
    private static final double MODAL_SIZE_RATIO = 0.6;         // 60% экрана для модальных окон
    private double screenWidth;
    private double screenHeight;
    @Override
    public void init() {
        // Получаем размеры основного экрана
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        this.screenWidth = screenBounds.getWidth();
        this.screenHeight = screenBounds.getHeight();
    }
    @Override
    public void start(Stage primaryStage) throws Exception {
        switchToLogin(primaryStage);
    }
    // ===== МЕТОДЫ ДЛЯ ПЕРЕКЛЮЧЕНИЯ МЕЖДУ ОКНАМИ =====
    public void switchToLogin(Stage stage) throws Exception {
        double width = screenWidth * LOGIN_SIZE_RATIO;
        double height = screenHeight * LOGIN_SIZE_RATIO;
        Parent root = FXMLLoader.load(getClass().getResource("login.fxml"));
        setupStage(stage, root, width, height, "Вход в систему - Контроль питания", false);
    }
    public void switchToRegistration(Stage stage) throws Exception {
        double width = screenWidth * REGISTRATION_SIZE_RATIO;
        double height = screenHeight * REGISTRATION_SIZE_RATIO;
        Parent root = FXMLLoader.load(getClass().getResource("registration.fxml"));
        setupStage(stage, root, width, height, "Регистрация - Контроль питания", false);
    }
    public void switchToDashboard(Stage stage) throws Exception {
        double width = screenWidth * DASHBOARD_SIZE_RATIO;
        double height = screenHeight * DASHBOARD_SIZE_RATIO;
        Parent root = FXMLLoader.load(getClass().getResource("dashboard.fxml"));
        setupStage(stage, root, width, height, "Панель управления - Контроль питания", false);
    }
    // Метод для модальных окон (добавление продукта и т.д.)
    public void showModalWindow(Stage ownerStage, String fxmlFile, String title) throws Exception {
        double width = screenWidth * MODAL_SIZE_RATIO;
        double height = screenHeight * MODAL_SIZE_RATIO;
        Stage modalStage = new Stage();
        Parent root = FXMLLoader.load(getClass().getResource(fxmlFile));
        setupStage(modalStage, root, width, height, title, true);
        // Делаем окно модальным
        modalStage.initOwner(ownerStage);
    }
    // ===== ВСПОМОГАТЕЛЬНЫЙ МЕТОД ДЛЯ НАСТРОЙКИ ОКНА =====
    private void setupStage(Stage stage, Parent root, double width, double height, String title, boolean isResizable) {
        stage.setTitle(title);
        stage.setScene(new Scene(root, width, height));
        if (!isResizable) {
            // Фиксированный размер
            stage.setMinWidth(width);
            stage.setMinHeight(height);
            stage.setMaxWidth(width);
            stage.setMaxHeight(height);
            stage.setResizable(false);
        } else {
            // Для модальных окон можно разрешить изменение размера
            stage.setMinWidth(width * 0.7);
            stage.setMinHeight(height * 0.7);
            stage.setResizable(true);
        }
        stage.centerOnScreen();
        if (!stage.isShowing()) {
            stage.show();
        }
    }
    // ===== СТАТИЧЕСКИЕ МЕТОДЫ ДЛЯ ДОСТУПА ИЗ КОНТРОЛЛЕРОВ =====
    public static void navigateToLogin(Stage currentStage) {
        try {
            MainApp app = new MainApp();
            app.init(); // Инициализируем размеры экрана
            app.switchToLogin(currentStage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void navigateToRegistration(Stage currentStage) {
        try {
            MainApp app = new MainApp();
            app.init();
            app.switchToRegistration(currentStage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void navigateToDashboard(Stage currentStage) {
        try {
            MainApp app = new MainApp();
            app.init();
            app.switchToDashboard(currentStage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void showProductModal(Stage ownerStage) {
        try {
            MainApp app = new MainApp();
            app.init();
            app.showModalWindow(ownerStage, "add_product.fxml", "Добавление продукта");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void main(String[] args) {
        launch(args);
    }
}