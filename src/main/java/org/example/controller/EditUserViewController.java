package org.example.controller;

import at.favre.lib.crypto.bcrypt.BCrypt;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.model.User;
import org.example.service.AlertService;
import org.example.service.GenericService;

/**
 * Kontroler widoku edycji użytkownika.
 * Odpowiada za edycję danych użytkownika, takich jak login, hasło i rola administratora.
 * Zapewnia metody do inicjalizacji widoku, ustawiania użytkownika do edycji oraz zapisywania zmodyfikowanych danych.
 */
public class EditUserViewController {
    private final AlertService alertService;
    private final GenericService<User> userService;

    @FXML
    private TextField loginField;

    @FXML
    private TextField passwordField;

    @FXML
    private CheckBox adminCheckBox;

    private User userToEdit;

    private static User staticUserToEdit;

    /**
     * Konstruktor kontrolera widoku edycji użytkownika.
     * Inicjalizuje usługi potrzebne do zarządzania użytkownikami.
     * Tworzy instancje GenericService dla User oraz AlertService.
     */
    public EditUserViewController() {
        this.userService = new GenericService<>(User.class);
        this.alertService = new AlertService();
    }

    /**
     * Ustawia użytkownika do edycji.
     * Przechowuje użytkownika w statycznym polu, aby można było go użyć podczas inicjalizacji widoku.
     * @param user Użytkownik do edycji.
     */
    public static void setUserForEdit(User user) {
        staticUserToEdit = user;
    }

    /**
     * Inicjalizuje widok edycji użytkownika.
     * Ustawia pola formularza na podstawie danych użytkownika.
     * Dodaje listener do pola adminCheckBox, aby śledzić zmiany.
     */
    @FXML
    private void initialize() {
        userToEdit = staticUserToEdit;
        staticUserToEdit = null;

        if (userToEdit == null) return;

        loginField.setText(userToEdit.getLogin());
        passwordField.setText("");

        Boolean state = userToEdit.getAdmin();
        adminCheckBox.setSelected(state != null && state);

        adminCheckBox.selectedProperty().addListener((observable, oldValue, newValue) -> UserViewController.setDataChanged(true));
    }

    /**
     * Zapisuje zmodyfikowane dane użytkownika.
     * Sprawdza poprawność danych i zapisuje je w bazie danych.
     * Wyświetla komunikaty o sukcesie lub błędzie w zależności od wyniku operacji.
     */
    @FXML
    private void saveEditedUser() {
        try {
            String login = loginField.getText();
            String password = passwordField.getText();

            if (login.trim().isEmpty()) {
                alertService.showErrorAlert("Błąd", "Login nie może być pusty!");
                return;
            }

            if (!password.trim().isEmpty()) {
                String hashedPassword = BCrypt.withDefaults().hashToString(12, password.toCharArray());
                userToEdit.setPassword(hashedPassword);
            }

            userToEdit.setLogin(login);
            userToEdit.setAdmin(adminCheckBox.isSelected());

            userService.save(userToEdit);

            alertService.showInfoAlert("Sukces", "Pracownik zapisany: " + userToEdit.getLogin());

            Stage stage = (Stage) loginField.getScene().getWindow();
            stage.close();
        } catch (Exception e) {
            alertService.showErrorAlert("Błąd", "Pracownik z tym loginem znajduje się już w bazie: " + userToEdit.getLogin());
        }
    }
}