package com.example.nutrition_system;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    private UserDAO userDAO = new UserDAO();
    public static User currentUser;

    @FXML
    protected void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (userDAO.authenticateUser(username, password)) {
            currentUser = userDAO.getUserByUsername(username);
            Stage stage = (Stage) usernameField.getScene().getWindow();
            MainApp.navigateToDashboard(stage);
        } else {
            showAlert("Ошибка", "Неверный логин или пароль");
        }
    }

    @FXML
    protected void handleRegister(ActionEvent event) {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        MainApp.navigateToRegistration(stage);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        // Настраиваем размер алерта
        alert.setResizable(false);
        alert.showAndWait();
    }
}