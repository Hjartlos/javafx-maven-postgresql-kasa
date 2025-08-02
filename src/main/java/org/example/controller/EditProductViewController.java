package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.model.Product;
import org.example.service.AlertService;
import org.example.service.GenericService;
import java.math.BigDecimal;
import java.util.List;

/**
 * Kontroler widoku edycji produktu.
 * Odpowiada za edycję danych produktu, takich jak nazwa, waga, cena i status dostępności.
 * Zapewnia metody do inicjalizacji widoku, ustawiania produktu do edycji oraz zapisywania zmodyfikowanych danych.
 */
public class EditProductViewController {

    private final AlertService alertService;

    private final GenericService<Product> productService;

    @FXML
    private TextField productNameField;

    @FXML
    private TextField productWeightField;

    @FXML
    private TextField productPriceField;

    @FXML
    private CheckBox statusCheckBox;

    private Product productToEdit;

    private static Product staticProductToEdit;

    /**
     * Konstruktor kontrolera widoku edycji produktu.
     * Inicjalizuje usługi potrzebne do zarządzania produktami.
     * Tworzy instancje GenericService dla Product oraz AlertService.
     */
    public EditProductViewController() {
        this.productService = new GenericService<>(Product.class);
        this.alertService = new AlertService();
    }

    /**
     * Ustawia produkt do edycji.
     * Przechowuje produkt w statycznym polu, aby można było go użyć podczas inicjalizacji widoku.
     * @param product Produkt do edycji.
     */
    public static void setProductForEdit(Product product) {
        staticProductToEdit = product;
    }

    /**
     * Inicjalizuje widok edycji produktu.
     * Ustawia pola formularza na podstawie danych produktu.
     * Dodaje listener do pola statusCheckBox, aby śledzić zmiany.
     */
    @FXML
    private void initialize() {
        productToEdit = staticProductToEdit;
        staticProductToEdit = null;

        if (productToEdit == null) return;

        productNameField.setText(productToEdit.getName());
        productWeightField.setText(productToEdit.getWeight().toString());
        productPriceField.setText(productToEdit.getPrice().toString());

        Boolean state = productToEdit.getStock();
        statusCheckBox.setSelected(state != null && state);
    }

    /**
     * Zapisuje zmodyfikowane dane produktu.
     * Sprawdza poprawność danych i zapisuje je w bazie danych.
     * Wyświetla komunikaty o sukcesie lub błędzie w zależności od wyniku operacji.
     */
    @FXML
    private void saveEditedProduct() {
        try {
            String name = productNameField.getText();
            String weightText = productWeightField.getText();
            String priceText = productPriceField.getText();

            if (name.trim().isEmpty() || weightText.trim().isEmpty() || priceText.trim().isEmpty()) {
                alertService.showErrorAlert("Błąd", "Wszystkie pola muszą być wypełnione.");
                return;
            }

            BigDecimal weight;
            BigDecimal price;
            try {
                weight = new BigDecimal(weightText);
                price = new BigDecimal(priceText);
            } catch (NumberFormatException e) {
                alertService.showErrorAlert("Błąd", "Waga i cena muszą być liczbami.");
                return;
            }

            if (isProductExists(name)) {
                alertService.showErrorAlert("Błąd", "Produkt o tej nazwie już istnieje!");
                return;
            }

            name = formatProductName(name);

            productToEdit.setName(name);
            productToEdit.setWeight(weight);
            productToEdit.setPrice(price);
            productToEdit.setStock(statusCheckBox.isSelected());

            productService.save(productToEdit);

            alertService.showInfoAlert("Sukces", "Produkt został zaktualizowany.");

            Stage stage = (Stage) productNameField.getScene().getWindow();
            stage.close();
        } catch (Exception e) {
            alertService.showErrorAlert("Błąd", "Wystąpił błąd podczas zapisywania produktu." + e.getMessage());
        }
    }

    /**
     * Sprawdza, czy produkt o podanej nazwie już istnieje.
     * @param productName Nazwa produktu do sprawdzenia.
     * @return true, jeśli produkt o podanej nazwie już istnieje, w przeciwnym razie false.
     */
    private boolean isProductExists(String productName) {
        List<Product> products = productService.getAll();
        return products.stream()
                .anyMatch(product -> !product.getId().equals(productToEdit.getId()) && product.getName().equalsIgnoreCase(productName));
    }

    /**
     * Formatuje nazwę produktu.
     * @param name Nazwa produktu do sformatowania.
     * @return Sformatowana nazwa produktu.
     */
    private String formatProductName(String name) {
        if (name == null || name.isEmpty()) {
            return name;
        }
        return name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();
    }
}