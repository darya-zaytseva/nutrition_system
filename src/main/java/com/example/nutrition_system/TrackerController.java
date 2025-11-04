package com.example.nutrition_system;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.format.DateTimeFormatter;
public class TrackerController {
    @FXML private ComboBox<Product> productCombo;
    @FXML private TextField quantityField;
    @FXML private ComboBox<String> mealTimeCombo;
    @FXML private TableView<MealEntry> entriesTable;
    @FXML private TableColumn<MealEntry, String> productCol;
    @FXML private TableColumn<MealEntry, Double> qtyCol;
    @FXML private TableColumn<MealEntry, String> mealCol;
    @FXML private TableColumn<MealEntry, String> timeCol;
    @FXML private Label summaryLabel;
    private MealEntryDAO mealEntryDAO = new MealEntryDAO();
    private ProductDAO productDAO = new ProductDAO();
    public void setMealEntryDAO(MealEntryDAO mealEntryDAO) {
        this.mealEntryDAO = mealEntryDAO;
    }
    public void setProductDAO(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }
    private ObservableList<MealEntry> entries = FXCollections.observableArrayList();
    @FXML
    public void initialize() {
        if (mealEntryDAO == null) {
            mealEntryDAO = new MealEntryDAO();
        }
        if (productDAO == null) {
            productDAO = new ProductDAO();
        }
        mealTimeCombo.getItems().addAll("Завтрак", "Обед", "Ужин", "Перекус");
        productCol.setCellValueFactory(cell -> {
            Product p = productDAO.getProductById(cell.getValue().getProductId());
            return p != null ? new SimpleStringProperty(p.getName()) : new SimpleStringProperty("?");
        });
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        mealCol.setCellValueFactory(new PropertyValueFactory<>("mealTime"));
        timeCol.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getConsumedAt().toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("HH:mm"))
        ));
        entriesTable.setItems(entries);
        productCombo.setItems(FXCollections.observableArrayList(productDAO.getAllProducts()));
        loadTodayEntries();
    }
    @FXML
    protected void addEntry(ActionEvent event) {
        Product selected = productCombo.getValue();
        if (selected == null) {
            showAlert("Выберите продукт");
            return;
        }
        try {
            double qty = Double.parseDouble(quantityField.getText());
            String mealTime = mealTimeCombo.getValue();
            if (mealTime == null) {
                showAlert("Выберите приём пищи");
                return;
            }
            MealEntry entry = new MealEntry(
                    LoginController.currentUser.getId(),
                    selected.getId(),
                    qty,
                    mealTime
            );
            if (mealEntryDAO.addMealEntry(entry)) {
                entries.add(entry);
                updateSummary();
                quantityField.clear();
            } else {
                showAlert("Ошибка добавления");
            }
        } catch (NumberFormatException e) {
            showAlert("Введите корректное количество");
        }
    }
    private void loadTodayEntries() {
        entries.clear();
        entries.addAll(mealEntryDAO.getTodaysEntries(LoginController.currentUser.getId()));
        updateSummary();
    }
    private void updateSummary() {
        DailySummary summary = new DailySummary();
        summary.goals = new com.example.nutrition_system.NutritionCalculator.NutritionGoals();
        for (MealEntry entry : entries) {
            Product p = productDAO.getProductById(entry.getProductId());
            if (p != null) {
                summary.addProduct(p, entry.getQuantity());
            }
        }
        summaryLabel.setText(
                String.format("Калории: %.1f | Белки: %.1fг | Жиры: %.1fг | Углеводы: %.1fг",
                        summary.totalCalories, summary.totalProtein, summary.totalFat, summary.totalCarbs)
        );
    }
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Внимание");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}