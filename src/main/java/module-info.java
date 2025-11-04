module com.example.nutrition_system {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;
    opens com.example.nutrition_system to javafx.fxml;
    exports com.example.nutrition_system;
}