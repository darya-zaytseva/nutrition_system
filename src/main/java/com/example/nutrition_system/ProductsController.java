package com.example.nutrition_system;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
public class ProductsController {
    @FXML private TextField searchField;
    @FXML private TableView<Product> productsTable;
    @FXML private TableColumn<Product, String> nameCol;
    @FXML private TableColumn<Product, String> categoryCol;
    @FXML private TableColumn<Product, Double> caloriesCol;
    @FXML private TableColumn<Product, Double> proteinCol;
    @FXML private TableColumn<Product, Double> fatCol;
    @FXML private TableColumn<Product, Double> carbsCol;
    // Добавьте этот метод в ProductsController.java
    @FXML
    protected void searchByCategory(ActionEvent event) {
        // Можно добавить кнопки для быстрого поиска по категориям
        String[] categories = {"Напитки", "Фрукты", "Овощи", "Мясо", "Рыба", "Молочные", "Крупы", "Орехи"};

        ChoiceDialog<String> dialog = new ChoiceDialog<>("Напитки", categories);
        dialog.setTitle("Поиск по категории");
        dialog.setHeaderText("Выберите категорию для поиска");
        dialog.setContentText("Категория:");

        dialog.showAndWait().ifPresent(category -> {
            products.setAll(productDAO.searchProductsByCategory(category));
        });
    }
    private ProductDAO productDAO = new ProductDAO();
    public void setProductDAO(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }
    private ObservableList<Product> products = FXCollections.observableArrayList();
    @FXML
    public void initialize() {
        if (productDAO == null) {
            productDAO = new ProductDAO();
        }
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        caloriesCol.setCellValueFactory(new PropertyValueFactory<>("calories"));
        proteinCol.setCellValueFactory(new PropertyValueFactory<>("protein"));
        fatCol.setCellValueFactory(new PropertyValueFactory<>("fat"));
        carbsCol.setCellValueFactory(new PropertyValueFactory<>("carbs"));
        productsTable.setItems(products);
        loadAllProducts();
    }
    @FXML
    protected void searchProducts(ActionEvent event) {
        String term = searchField.getText().trim();
        if (term.isEmpty()) {
            loadAllProducts();
        } else {
            products.setAll(productDAO.searchProducts(term));
        }
    }
    @FXML
    protected void addProduct(ActionEvent event) {
        Dialog<Product> dialog = new Dialog<>();
        dialog.setTitle("Добавить продукт");
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        TextField nameField = new TextField();
        nameField.setPromptText("Название");
        TextField categoryField = new TextField();
        categoryField.setPromptText("Категория");
        TextField caloriesField = new TextField();
        caloriesField.setPromptText("Калории");
        TextField proteinField = new TextField();
        proteinField.setPromptText("Белки");
        TextField fatField = new TextField();
        fatField.setPromptText("Жиры");
        TextField carbsField = new TextField();
        carbsField.setPromptText("Углеводы");
        grid.add(new Label("Название:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Категория:"), 0, 1);
        grid.add(categoryField, 1, 1);
        grid.add(new Label("Калории:"), 0, 2);
        grid.add(caloriesField, 1, 2);
        grid.add(new Label("Белки (г):"), 0, 3);
        grid.add(proteinField, 1, 3);
        grid.add(new Label("Жиры (г):"), 0, 4);
        grid.add(fatField, 1, 4);
        grid.add(new Label("Углеводы (г):"), 0, 5);
        grid.add(carbsField, 1, 5);
        dialogPane.setContent(grid);
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                try {
                    return new Product(
                            nameField.getText(),
                            categoryField.getText(),
                            Double.parseDouble(caloriesField.getText()),
                            Double.parseDouble(proteinField.getText()),
                            Double.parseDouble(fatField.getText()),
                            Double.parseDouble(carbsField.getText())
                    );
                } catch (NumberFormatException e) {
                    showAlert("Введите корректные числовые значения");
                    return null;
                }
            }
            return null;
        });
        dialog.showAndWait().ifPresent(product -> {
            if (productDAO.addProduct(product)) {
                products.add(product);
                showAlert("Продукт добавлен!");
            } else {
                showAlert("Ошибка добавления");
            }
        });
    }
    private void loadAllProducts() {
        products.setAll(productDAO.getAllProducts());
    }
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Информация");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}