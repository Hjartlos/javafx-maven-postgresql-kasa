package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import org.example.model.User;
import org.example.service.AlertService;
import org.example.service.StageService;

/**
 * Kontroler głównego widoku aplikacji.
 * Odpowiada za przełączanie między różnymi widokami oraz zarządzanie rolami użytkowników.
 */
public class MainViewController {

    @FXML
    private BorderPane mainPane;

    @FXML
    private ToggleButton userToggle;

    private final AlertService alertService;

    private static User currentUser;

    /**
     * Konstruktor kontrolera głównego widoku.
     * Inicjalizuje usługę alertów.
     */
    public MainViewController() {
        this.alertService = new AlertService();
    }

    /**
     * Ustawia bieżącego użytkownika.
     * @param user Bieżący użytkownik.
     */
    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    /**
     * Zwraca bieżącego użytkownika.
     * @return Bieżący użytkownik.
     */
    public static User getCurrentUser() {
        return currentUser;
    }

    /**
     * Inicjalizuje widok główny.
     * Sprawdza rolę użytkownika.
     */
    @FXML
    private void initialize() {
        checkUserRole();
    }

    /**
     * Sprawdza rolę bieżącego użytkownika.
     * Wyłącza przycisk użytkowników, jeśli użytkownik nie jest administratorem.
     */
    private void checkUserRole() {
        if (currentUser == null || !Boolean.TRUE.equals(currentUser.getAdmin())) {
            userToggle.setDisable(true);
        }
    }

    /**
     * Przełącza widok na stronę sprzedaży.
     * Ładuje widok `SaleView.fxml` i przełącza scenę.
     * Wyświetla komunikat o błędzie w przypadku niepowodzenia.
     */
    @FXML
    private void switchToSalePage() {
        try {
            StageService.switchScene("SaleView.fxml");
        } catch (Exception e) {
            alertService.showErrorAlert("Błąd", "Nie udało się przełączyć na SaleView.fxml: " + e.getMessage());
        }
    }

    /**
     * Przełącza widok na stronę produktów.
     * Ładuje widok `ProductView.fxml` i ustawia go w głównym panelu.
     * Wyświetla komunikat o błędzie w przypadku niepowodzenia.
     */
    @FXML
    private void switchToProductPage() {
        Pane view = StageService.getPage("ProductView.fxml");
        if (view != null) {
            mainPane.setCenter(view);
        } else {
            alertService.showErrorAlert("Błąd", "Nie udało się przełączyć na widok produktów.");
        }
    }

    /**
     * Przełącza widok na stronę transakcji.
     * Ładuje widok `TransactionView.fxml` i ustawia go w głównym panelu.
     * Wyświetla komunikat o błędzie w przypadku niepowodzenia.
     */
    @FXML
    private void switchToTransactionPage() {
        Pane view = StageService.getPage("TransactionView.fxml");
        if (view != null) {
            mainPane.setCenter(view);
        } else {
            alertService.showErrorAlert("Błąd", "Nie udało się przełączyć na widok transakcji.");
        }
    }

    /**
     * Przełącza widok na stronę użytkowników.
     * Ładuje widok `UserView.fxml` i ustawia go w głównym panelu.
     * Wyświetla komunikat o błędzie w przypadku niepowodzenia.
     */
    @FXML
    private void switchToUsersPage() {
        Pane view = StageService.getPage("UserView.fxml");
        if (view != null) {
            mainPane.setCenter(view);
        } else {
            alertService.showErrorAlert("Błąd", "Nie udało się przełączyć na widok użytkowników.");
        }
    }

    /**
     * Przełącza widok na stronę logowania.
     * Ładuje widok `LoginView.fxml` i przełącza scenę.
     * Wyświetla komunikat o błędzie w przypadku niepowodzenia.
     */
    @FXML
    private void switchToLoginPage() {
        try {
            StageService.switchScene("LoginView.fxml");
        } catch (Exception e) {
            alertService.showErrorAlert("Błąd", "Nie udało się przełączyć na LoginView.fxml: " + e.getMessage());
        }
    }
}