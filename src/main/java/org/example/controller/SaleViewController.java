package org.example.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.model.Product;
import org.example.model.Transaction;
import org.example.model.TransactionItem;
import org.example.model.TransactionItemId;
import org.example.service.AlertService;
import org.example.service.GenericService;
import org.example.service.StageService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

/**
 * Kontroler widoku sprzedaży.
 * Odpowiada za zarządzanie koszykiem zakupów, płatnościami oraz interakcjami użytkownika.
 */
public class SaleViewController {

    private static ObservableList<TransactionItem> savedCartItems = FXCollections.observableArrayList();

    @FXML
    private TextField productIdField;

    @FXML
    private TextField quantityField;

    @FXML
    private TableView<TransactionItem> cartTableView;

    @FXML
    private TableColumn<TransactionItem, String> productNameColumn;

    @FXML
    private TableColumn<TransactionItem, Integer> productQuantityColumn;

    @FXML
    private TableColumn<TransactionItem, BigDecimal> productPriceColumn;

    @FXML
    private TableColumn<TransactionItem, BigDecimal> productTotalPriceColumn;

    @FXML
    private Label totalAmountLabel;

    @FXML
    private ComboBox<String> paymentMethodComboBox;

    @FXML
    private TextField cashPaymentField;

    @FXML
    private Button addToCartButton;

    @FXML
    private Button removeFromCartButton;

    @FXML
    private Button finalizePaymentButton;

    private final AlertService alertService;

    private final GenericService<Product> productService;
    private final GenericService<Transaction> transactionService;
    private final GenericService<TransactionItem> transactionItemService;

    private final ObservableList<TransactionItem> cartItems = FXCollections.observableArrayList();
    private BigDecimal totalAmount = BigDecimal.ZERO;

    /**
     * Konstruktor kontrolera widoku sprzedaży.
     * Inicjalizuje usługi potrzebne do zarządzania sprzedażą.
     */
    public SaleViewController() {
        this.productService = new GenericService<>(Product.class);
        this.transactionService = new GenericService<>(Transaction.class);
        this.transactionItemService = new GenericService<>(TransactionItem.class);
        this.alertService = new AlertService();
    }

    /**
     * Inicjalizuje widok sprzedaży.
     * Ustawia kolumny tabeli, ładuje dane produktów oraz konfiguruje interakcje użytkownika.
     * Wywoływana automatycznie po załadowaniu FXML.
     */
    @FXML
    public void initialize() {
        initializeTableColumns();
        cartTableView.setItems(cartItems);

        quantityField.textProperty().addListener((observable, oldValue, newValue) -> validateInput());

        cartItems.addListener((ListChangeListener.Change<? extends TransactionItem> change) -> {
            calculateTotalAmount();
            validateFinalizeButton();
        });

        paymentMethodComboBox.setItems(FXCollections.observableArrayList("Gotówka", "Karta", "Blik"));
        removeFromCartButton.setDisable(true);
        addToCartButton.setDisable(true);
        paymentMethodComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            cashPaymentField.setDisable(!"Gotówka".equalsIgnoreCase(newValue));
            if (!"Gotówka".equalsIgnoreCase(newValue)) {
                cashPaymentField.clear();
            }
            validateFinalizeButton();
        });

        cashPaymentField.textProperty().addListener((observable, oldValue, newValue) -> validateFinalizeButton());

        cartTableView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) ->
                removeFromCartButton.setDisable(newValue == null));

        if (!savedCartItems.isEmpty()) {
            cartItems.addAll(savedCartItems);
            calculateTotalAmount();
        }

        validateFinalizeButton();
    }

    /**
     * Inicjalizuje kolumny tabeli koszyka.
     * Ustawia powiązania między kolumnami a polami klasy TransactionItem.
     */
    private void initializeTableColumns() {
        productNameColumn.setCellValueFactory(data -> {
            if (data.getValue().getProduct() != null) {
                return new SimpleStringProperty(data.getValue().getProduct().getName());
            } else {
                return null;
            }
        });
        productQuantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        productPriceColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        productTotalPriceColumn.setCellValueFactory(new PropertyValueFactory<>("total"));
    }

    /**
     * Usuwa wybrany produkt z koszyka.
     * Aktualizuje całkowitą kwotę po usunięciu produktu.
     */
    @FXML
    private void removeFromCart() {
        TransactionItem selectedItem = cartTableView.getSelectionModel().getSelectedItem();
        if (selectedItem != null) {
            cartItems.remove(selectedItem);
            calculateTotalAmount();
            cartTableView.getSelectionModel().clearSelection();
            removeFromCartButton.setDisable(true);
        }
    }

    /**
     * Waliduje dane wejściowe użytkownika.
     * Sprawdza, czy wprowadzono kod produktu i poprawną ilość.
     * Włącza lub wyłącza przycisk dodawania do koszyka w zależności od poprawności danych.
     */
    private void validateInput() {
        String productId = productIdField.getText().trim();
        String quantityText = quantityField.getText().trim();

        try {
            int quantity = Integer.parseInt(quantityText);
            addToCartButton.setDisable(productId.isEmpty() || quantity <= 0);
        } catch (NumberFormatException e) {
            addToCartButton.setDisable(true);
        }
    }

    /**
     * Oblicza całkowitą kwotę za produkty w koszyku.
     * Sumuje ceny wszystkich produktów w koszyku i wyświetla wynik.
     */
    private void calculateTotalAmount() {
        totalAmount = cartItems.stream()
                .map(TransactionItem::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        totalAmountLabel.setText(totalAmount.toString());
    }

    /**
     * Dodaje wybrany produkt do koszyka.
     * Aktualizuje ilość produktu, jeśli już istnieje w koszyku, lub dodaje nowy produkt.
     * Sprawdza, czy produkt jest dostępny w magazynie.
     */
    @FXML
    private void addToCart() {
        String productCode = productIdField.getText().trim();
        String quantityText = quantityField.getText().trim();

        int quantity;
        try {
            quantity = Integer.parseInt(quantityText);
            if (quantity <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            alertService.showErrorAlert("Błąd", "Ilość musi być liczbą większą od 0.");
            return;
        }

        Product selectedProduct = productService.getAll().stream()
                .filter(product -> product.getId().toString().equals(productCode))
                .findFirst()
                .orElse(null);

        if (selectedProduct == null) {
            alertService.showErrorAlert("Błąd", "Nie znaleziono produktu o podanym kodzie.");
            return;
        }

        if (!selectedProduct.getStock()) {
            alertService.showErrorAlert("Błąd", "Produkt nie jest dostępny w magazynie.");
            return;
        }

        Optional<TransactionItem> existingItem = cartItems.stream()
                .filter(item -> item.getProduct().getId().equals(selectedProduct.getId()))
                .findFirst();

        if (existingItem.isPresent()) {
            TransactionItem transactionItem = existingItem.get();
            transactionItem.setQuantity(transactionItem.getQuantity() + quantity);
            BigDecimal newTotal = transactionItem.getAmount().multiply(BigDecimal.valueOf(transactionItem.getQuantity()));
            transactionItem.setTotal(newTotal);
            cartTableView.refresh();
            alertService.showInfoAlert("Aktualizacja", "Zaktualizowano ilość produktu: " + selectedProduct.getName());
        } else {
            BigDecimal totalPrice = selectedProduct.getPrice().multiply(BigDecimal.valueOf(quantity));

            TransactionItem transactionItem = new TransactionItem();
            transactionItem.setProduct(selectedProduct);
            transactionItem.setQuantity(quantity);
            transactionItem.setAmount(selectedProduct.getPrice());
            transactionItem.setTotal(totalPrice);

            cartItems.add(transactionItem);
        }
        productIdField.clear();
        quantityField.clear();

        calculateTotalAmount();
    }

    /**
     * Finalizuje płatność za produkty w koszyku.
     * Sprawdza metodę płatności, oblicza resztę i zapisuje transakcję w bazie danych.
     * Wyświetla komunikaty o sukcesie lub błędzie.
     */
    @FXML
    private void finalizePayment() {
        try {
            String paymentMethod = paymentMethodComboBox.getValue();
            BigDecimal paymentAmount = totalAmount;
            BigDecimal change = BigDecimal.ZERO;

            if ("Gotówka".equalsIgnoreCase(paymentMethod)) {
                String cashInput = cashPaymentField.getText().trim();
                BigDecimal cashPaid = new BigDecimal(cashInput);
                change = cashPaid.subtract(totalAmount);
                alertService.showInfoAlert("Reszta", "Twoja reszta wynosi: " + change + " zł");
                paymentAmount = cashPaid;
            }

            Transaction transaction = new Transaction();
            transaction.setTotal(totalAmount);
            transaction.setPaymentMethod(paymentMethod);
            transaction.setPayment(paymentAmount);
            transaction.setTransactionDate(Instant.now());
            transaction.setChange(change);

            transactionService.save(transaction);

            if (transaction.getId() == null) {
                throw new IllegalStateException("Nie udało się zapisać transakcji w bazie danych.");
            }

            for (TransactionItem item : cartItems) {
                TransactionItemId itemId = new TransactionItemId();
                itemId.setProductId(item.getProduct().getId());
                itemId.setTransactionId(transaction.getId());
                item.setId(itemId);
                item.setTransaction(transaction);
                transactionItemService.save(item);
            }

            alertService.showInfoAlert("Sukces", "Płatność została sfinalizowana. Dziękujemy za zakupy!");

            cartItems.clear();
            calculateTotalAmount();
            cashPaymentField.clear();

        } catch (Exception e) {
            alertService.showErrorAlert("Błąd", "Nie udało się sfinalizować płatności. Spróbuj ponownie.");
        }
    }

    /**
     * Waliduje przycisk finalizacji płatności.
     * Sprawdza, czy koszyk nie jest pusty, metoda płatności jest wybrana i płatność gotówką jest poprawna.
     */
    private void validateFinalizeButton() {
        boolean isCartEmpty = cartItems.isEmpty();
        boolean isPaymentMethodSelected = paymentMethodComboBox.getValue() != null && !paymentMethodComboBox.getValue().isEmpty();
        boolean isCashPaymentValid = true;

        if ("Gotówka".equalsIgnoreCase(paymentMethodComboBox.getValue())) {
            String cashInput = cashPaymentField.getText().trim();
            try {
                BigDecimal cashPaid = new BigDecimal(cashInput);
                isCashPaymentValid = cashPaid.compareTo(totalAmount) >= 0;
            } catch (NumberFormatException e) {
                isCashPaymentValid = false;
            }
        }

        finalizePaymentButton.setDisable(isCartEmpty || !isPaymentMethodSelected || !isCashPaymentValid);
    }

    /**
     * Przełącza widok na stronę główną.
     * Zapisuje aktualny stan koszyka przed przełączeniem widoku.
     */
    @FXML
    private void switchToMenuPage() {
        try {
            savedCartItems.setAll(cartItems);
            StageService.switchScene("MainView.fxml");
        } catch (Exception e) {
            alertService.showErrorAlert("Błąd", "Nie udało się przełączyć na widok główny: " + e.getMessage());
        }
    }
}