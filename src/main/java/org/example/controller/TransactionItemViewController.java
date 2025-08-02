package org.example.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.model.TransactionItem;
import org.example.service.GenericService;
import java.math.BigDecimal;
import java.util.List;

/**
 * Kontroler widoku pozycji transakcji.
 * Odpowiada za zarządzanie tabelą pozycji transakcji oraz etykietą całkowitej kwoty.
 * Zapewnia metody do ładowania, wyświetlania i zarządzania pozycjami transakcji.
 */
public class TransactionItemViewController {

    @FXML
    private TableView<TransactionItem> receiptTable;

    @FXML
    private TableColumn<TransactionItem, String> productNameColumn;

    @FXML
    private TableColumn<TransactionItem, Integer> quantityColumn;

    @FXML
    private TableColumn<TransactionItem, BigDecimal> unitPriceColumn;

    @FXML
    private TableColumn<TransactionItem, BigDecimal> totalPriceColumn;

    @FXML
    private Label totalAmountLabel;

    private final GenericService<TransactionItem> transactionItemService;

    private Integer transactionId;

    private static Integer staticTransactionId;

    /**
     * Konstruktor kontrolera widoku pozycji transakcji.
     * Inicjalizuje usługę potrzebną do zarządzania pozycjami transakcji.
     * Tworzy instancję GenericService dla TransactionItem.
     */
    public TransactionItemViewController() {
        this.transactionItemService = new GenericService<>(TransactionItem.class);
    }

    /**
     * Ustawia ID transakcji.
     * @param transactionId ID transakcji.
     * Używane do ładowania odpowiednich pozycji transakcji.
     */
    public static void setTransactionId(Integer transactionId) {
        System.out.println("Ustawienie ID transakcji: " + transactionId);
        staticTransactionId = transactionId;
    }

    /**
     * Inicjalizuje widok pozycji transakcji.
     * Ustawia kolumny tabeli oraz ładuje dane pozycji transakcji.
     * Wywoływana automatycznie po załadowaniu FXML.
     */
    @FXML
    public void initialize() {
        transactionId = staticTransactionId;
        staticTransactionId = null;

        // Jeśli ID nie zostało ustawione, zakończ
        if (transactionId == null) return;

        // Konfiguracja kolumn tabeli
        productNameColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getProduct().getName()));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        unitPriceColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        totalPriceColumn.setCellValueFactory(new PropertyValueFactory<>("total"));

        // Wczytaj dane
        loadTransactionItems();
    }

    /**
     * Ładuje dane pozycji transakcji do tabeli.
     * Oblicza całkowitą kwotę transakcji.
     * Pobiera listę pozycji transakcji z serwisu i ustawia ją w tabeli.
     */
    private void loadTransactionItems() {
        if (transactionId != null) {
            System.out.println("Ładowanie danych dla ID transakcji: " + transactionId);

            // Pobierz listę obiektów
            List<TransactionItem> items = transactionItemService.getByField("transaction_id", transactionId);

            if (!items.isEmpty()) {
                ObservableList<TransactionItem> observableItems = FXCollections.observableArrayList(items);
                receiptTable.setItems(observableItems);

                BigDecimal totalAmount = items.stream()
                        .map(TransactionItem::getTotal)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                totalAmountLabel.setText(totalAmount.toString());
            } else {
                System.out.println("Brak danych dla transakcji o ID: " + transactionId);
            }
        } else {
            System.out.println("Brak ustawionego ID transakcji.");
        }
    }
}