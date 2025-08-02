package org.example.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.model.Product;
import org.example.model.User;
import org.example.service.GenericService;
import org.example.service.StageService;
import org.example.service.AlertService;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Kontroler widoku produktów.
 * Odpowiada za zarządzanie tabelą produktów oraz przyciskami dodawania, edycji i usuwania produktów.
 * Zapewnia metody do ładowania, filtrowania i zarządzania produktami w tabeli.
 */
public class ProductViewController {

    private final StageService stageService;

    /**
     * Konstruktor kontrolera widoku produktów.
     * Inicjalizuje usługi potrzebne do zarządzania produktami.
     * Tworzy instancje GenericService dla Product oraz StageService i AlertService.
     */
    public ProductViewController() {
        this.productService = new GenericService<>(Product.class);
        this.stageService = new StageService();
        this.alertService = new AlertService();
    }

    @FXML
    private TableView<Product> productTable;

    @FXML
    private TableColumn<Product, Integer> idColumn;

    @FXML
    private TableColumn<Product, String> nameColumn;

    @FXML
    private TableColumn<Product, BigDecimal> weightColumn;

    @FXML
    private TableColumn<Product, BigDecimal> priceColumn;

    @FXML
    private TableColumn<Product, String> availableColumn;

    @FXML
    private TextField searchField;

    @FXML
    private Button addProductButton;

    @FXML
    private Button editProductButton;

    @FXML
    private Button removeProductButton;

    private final GenericService<Product> productService;

    private final AlertService alertService;

    /**
     * Inicjalizuje widok produktów.
     * Ustawia kolumny tabeli oraz ładuje dane produktów.
     * Konfiguruje interakcje użytkownika, takie jak filtrowanie i sprawdzanie roli użytkownika.
     */
    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        weightColumn.setCellValueFactory(new PropertyValueFactory<>("weight"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        availableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(Boolean.TRUE.equals(cellData.getValue().getStock()) ? "Tak" : "Nie")
        );

        loadProductTable();

        checkUserRole();

        searchField.textProperty().addListener((observable, oldValue, newValue) -> filterProductTable(newValue));
    }

    /**
     * Filtruje tabelę produktów na podstawie tekstu wyszukiwania.
     * @param searchText Tekst wyszukiwania.
     * Przefiltrowane produkty są sortowane i wyświetlane w tabeli.
     */
    private void filterProductTable(String searchText) {
        List<Product> productList = productService.getAll();

        if (searchText != null && !searchText.isEmpty()) {
            productList = productList.stream()
                    .filter(product -> product.getName().toLowerCase().contains(searchText.toLowerCase()))
                    .collect(Collectors.toList());
        }

        productList.sort(Comparator.comparing(Product::getId));

        ObservableList<Product> observableProductList = FXCollections.observableArrayList(productList);

        productTable.setItems(observableProductList);
    }

    /**
     * Ładuje dane produktów do tabeli.
     * Sortuje produkty przed wyświetleniem.
     * Wywołuje metodę filtrowania tabeli produktów.
     */
    private void loadProductTable() {
        filterProductTable(searchField.getText());
    }

    /**
     * Sprawdza rolę bieżącego użytkownika.
     * Ustawia dostępność przycisków w zależności od roli użytkownika.
     * Jeśli użytkownik jest administratorem, przyciski są aktywne.
     */
    private void checkUserRole() {
        User currentUser = MainViewController.getCurrentUser();
        boolean isAdmin = currentUser != null && Boolean.TRUE.equals(currentUser.getAdmin());

        addProductButton.setDisable(!isAdmin);
        editProductButton.setDisable(!isAdmin);
        removeProductButton.setDisable(!isAdmin);
    }

    /**
     * Dodaje nowy produkt.
     * Otwiera okno dialogowe do dodawania produktu.
     * Po dodaniu produktu, tabela produktów jest odświeżana.
     */
    public void addProduct() {
        stageService.openDialog("AddProductView.fxml", "Dodaj produkt");
        loadProductTable();
    }

    /**
     * Edytuje wybrany produkt.
     * Otwiera okno dialogowe do edycji produktu.
     * Jeśli żaden produkt nie jest zaznaczony, wyświetla komunikat o błędzie.
     */
    public void editProduct() {
        Product selectedProduct = productTable.getSelectionModel().getSelectedItem();

        if (selectedProduct == null) {
            alertService.showErrorAlert("Błąd", "Nie zaznaczono żadnego produktu do edycji.");
        } else {
            EditProductViewController.setProductForEdit(selectedProduct);
            stageService.openDialog("EditProductView.fxml", "Edytuj produkt");
            loadProductTable();
        }
    }

    /**
     * Usuwa wybrany produkt.
     * Wyświetla komunikaty o sukcesie lub błędzie.
     * Jeśli żaden produkt nie jest zaznaczony, wyświetla komunikat o błędzie.
     */
    @FXML
    public void removeProduct() {
        Product selectedProduct = productTable.getSelectionModel().getSelectedItem();

        if (selectedProduct == null) {
            alertService.showErrorAlert("Błąd","Nie zaznaczono żadnego produktu do usunięcia.");
            return;
        }

        try {
            productService.delete(selectedProduct);

            alertService.showInfoAlert("Sukces","Produkt został usunięty: " + selectedProduct.getName());

            loadProductTable();

        } catch (Exception e) {
            System.err.println("Błąd podczas usuwania produktu: " + e.getMessage());
        }
    }
}