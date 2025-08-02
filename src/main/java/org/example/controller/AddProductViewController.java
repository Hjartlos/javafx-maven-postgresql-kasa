package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.model.Product;
import org.example.service.AlertService;
import org.example.service.GenericService;

import java.math.BigDecimal;
import java.util.List;

/**
 * Kontroler widoku dodawania produktu.
 * Odpowiada za dodawanie nowych produktów do systemu.
 */
public class AddProductViewController {

    private final AlertService alertService;

    private final GenericService<Product> productService;

    @FXML
    private TextField productNameField;

    @FXML
    private TextField productWeightField;

    @FXML
    private TextField productPriceField;

    /**
     * Konstruktor kontrolera widoku dodawania produktu.
     * Inicjalizuje usługi potrzebne do zarządzania produktami.
     * Tworzy instancje GenericService dla Product oraz AlertService.
     */
    public AddProductViewController() {
        this.productService = new GenericService<>(Product.class);
        this.alertService = new AlertService();
    }

    /**
     * Zapisuje nowy produkt.
     * Sprawdza poprawność danych i zapisuje je w bazie danych.
     * Wyświetla komunikaty o sukcesie lub błędzie w zależności od wyniku operacji.
     */
    @FXML
    private void saveProduct() {
        try {
            String name = productNameField.getText();
            String weightText = productWeightField.getText();
            String priceText = productPriceField.getText();

            if (name == null || name.trim().isEmpty()) {
                alertService.showErrorAlert("Błąd", "Pole Nazwa nie może być puste!");
                return;
            }

            if (weightText == null || weightText.trim().isEmpty()) {
                alertService.showErrorAlert("Błąd", "Pole Waga nie może być puste!");
                return;
            }

            if (priceText == null || priceText.trim().isEmpty()) {
                alertService.showErrorAlert("Błąd", "Pole Cena nie może być puste!");
                return;
            }

            BigDecimal weight;
            BigDecimal price;
            try {
                weight = new BigDecimal(weightText);
            } catch (NumberFormatException e) {
                alertService.showErrorAlert("Błąd", "Pole Waga musi zawierać poprawną liczbę!");
                return;
            }

            try {
                price = new BigDecimal(priceText);
            } catch (NumberFormatException e) {
                alertService.showErrorAlert("Błąd", "Pole Cena musi zawierać poprawną liczbę!");
                return;
            }

            if (isProductExists(name)) {
                alertService.showErrorAlert("Błąd", "Produkt o tej nazwie już istnieje!");
                return;
            }

            name = formatProductName(name);

            Product product = new Product();
            product.setName(name);
            product.setWeight(weight);
            product.setPrice(price);
            product.setStock(true);

            // Zapisz produkt do bazy danych
            productService.save(product);

            alertService.showInfoAlert("Sukces", "Produkt zapisany w bazie: " + name);

            Stage stage = (Stage) productNameField.getScene().getWindow();
            stage.close();
        } catch (Exception e) {
            alertService.showErrorAlert("Błąd", "Wystąpił błąd podczas zapisywania produktu: " + e.getMessage());
        }
    }

    /**
     * Sprawdza, czy produkt o podanej nazwie już istnieje.
     * Przeszukuje bazę danych w poszukiwaniu produktu o tej samej nazwie.
     * @param productName Nazwa produktu do sprawdzenia.
     * @return true, jeśli produkt o podanej nazwie już istnieje, w przeciwnym razie false.
     */
    private boolean isProductExists(String productName) {
        List<Product> products = productService.getAll();
        return products.stream()
                .anyMatch(product -> product.getName().equalsIgnoreCase(productName));
    }

    /**
     * Formatuje nazwę produktu.
     * Zmienia pierwszą literę na wielką, a pozostałe na małe.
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