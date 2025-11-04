package com.example.nutrition_system;
import javafx.fxml.FXML;
public class DashboardController {
    private static User currentUser;
    public static void setCurrentUser(User user) {
        currentUser = user;
    }
    @FXML
    public void initialize() {
        if (currentUser != null) {
            System.out.println("User: " + currentUser.getUsername());
        }
    }
}