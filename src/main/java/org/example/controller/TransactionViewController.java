package org.example.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import org.example.model.Transaction;
import org.example.model.User;
import org.example.service.GenericService;
import org.example.service.StageService;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

/**
 * Kontroler widoku transakcji.
 * Odpowiada za zarządzanie tabelą transakcji oraz przyciskiem szczegółów.
 * Zapewnia metody do ładowania, wyświetlania i zarządzania transakcjami.
 */
public class TransactionViewController {

    @FXML
    private TableView<Transaction> transactionTable;

    @FXML
    private TableColumn<Transaction, Integer> idColumn;

    @FXML
    private TableColumn<Transaction, String> paymentMethodColumn;

    @FXML
    private TableColumn<Transaction, BigDecimal> totalAmountColumn;

    @FXML
    private TableColumn<Transaction, BigDecimal> paymentAmountColumn;

    @FXML
    private TableColumn<Transaction, BigDecimal> changeAmountColumn;

    @FXML
    private TableColumn<Transaction, Instant> transactionDateColumn;

    @FXML
    private Button detailsButton;

    private final GenericService<Transaction> transactionService;

    private final StageService stageService;

    private Transaction selectedTransaction;

    /**
     * Konstruktor kontrolera widoku transakcji.
     * Inicjalizuje usługi potrzebne do zarządzania transakcjami.
     * Tworzy instancje GenericService i StageService.
     */
    public TransactionViewController() {
        this.transactionService = new GenericService<>(Transaction.class);
        this.stageService = new StageService();
    }

    /**
     * Inicjalizuje widok transakcji.
     * Ustawia kolumny tabeli oraz ładuje dane transakcji.
     * Wywoływana automatycznie po załadowaniu FXML.
     */
    @FXML
    public void initialize() {
        // Powiąż kolumny z polami klasy Transaction
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        paymentMethodColumn.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        totalAmountColumn.setCellValueFactory(new PropertyValueFactory<>("total"));
        paymentAmountColumn.setCellValueFactory(new PropertyValueFactory<>("payment"));
        changeAmountColumn.setCellValueFactory(new PropertyValueFactory<>("change"));
        transactionDateColumn.setCellValueFactory(new PropertyValueFactory<>("transactionDate"));

        // Ustaw niestandardowy sposób wyświetlania daty
        transactionDateColumn.setCellFactory(column -> new TableCell<Transaction, Instant>() {
            private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            @Override
            protected void updateItem(Instant item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(formatter.format(item.atZone(java.time.ZoneId.systemDefault()).toLocalDateTime()));
                }
            }
        });

        loadTransactionTable();

        detailsButton.setDisable(true);

        transactionTable.setOnMouseClicked(this::handleTransactionSelection);
    }

    /**
     * Ładuje dane transakcji do tabeli.
     * Sortuje transakcje przed wyświetleniem.
     * Pobiera listę transakcji z serwisu i ustawia ją w tabeli.
     */
    private void loadTransactionTable() {
        List<Transaction> transactionList = transactionService.getAll();

        transactionList.sort(Comparator.comparing(Transaction::getId));

        ObservableList<Transaction> observableTransactionList = FXCollections.observableArrayList(transactionList);

        transactionTable.setItems(observableTransactionList);
    }

    /**
     * Sprawdza, czy bieżący użytkownik jest administratorem.
     * @return true, jeśli użytkownik jest administratorem, w przeciwnym razie false.
     */
    private boolean isAdmin() {
        User currentUser = MainViewController.getCurrentUser();
        return currentUser != null && Boolean.TRUE.equals(currentUser.getAdmin());
    }

    /**
     * Obsługuje wybór transakcji w tabeli.
     * @param event Zdarzenie kliknięcia myszy.
     * Ustawia wybraną transakcję i włącza przycisk szczegółów, jeśli użytkownik jest administratorem.
     */
    private void handleTransactionSelection(MouseEvent event) {
        selectedTransaction = transactionTable.getSelectionModel().getSelectedItem();
        detailsButton.setDisable(selectedTransaction == null || !isAdmin());
    }

    /**
     * Obsługuje kliknięcie przycisku szczegółów.
     * Otwiera okno dialogowe ze szczegółami transakcji.
     * Wywoływana po kliknięciu przycisku szczegółów.
     */
    @FXML
    public void handleDetailsButtonClick() {
        if (isAdmin() && selectedTransaction != null) {
            TransactionItemViewController.setTransactionId(selectedTransaction.getId());
            stageService.openDialog("TransactionItemView.fxml", "Szczegóły transakcji");
        }
    }
}