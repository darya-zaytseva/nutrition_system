package com.example.nutrition_system;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class RegistrationController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField emailField;
    private UserDAO userDAO = new UserDAO();

    @FXML
    protected void handleRegister(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        String email = emailField.getText();

        if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
            showAlert("Ошибка", "Все поля обязательны для заполнения");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showAlert("Ошибка", "Пароли не совпадают");
            return;
        }

        if (userDAO.getUserByUsername(username) != null) {
            showAlert("Ошибка", "Пользователь с таким именем уже существует");
            return;
        }

        User newUser = new User(username, password, email);
        if (userDAO.createUser(newUser)) {
            showAlert("Успех", "Регистрация прошла успешно!");

            // Автоматический вход после регистрации
            LoginController.currentUser = newUser;
            Stage stage = (Stage) usernameField.getScene().getWindow();
            MainApp.navigateToDashboard(stage);
        } else {
            showAlert("Ошибка", "Ошибка при регистрации");
        }
    }

    @FXML
    protected void handleLogin(ActionEvent event) {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        MainApp.navigateToLogin(stage);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.setResizable(false);
        alert.showAndWait();
    }
}