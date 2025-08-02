package org.example.controller;

import at.favre.lib.crypto.bcrypt.BCrypt;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.model.User;
import org.example.service.AlertService;
import org.example.service.GenericService;

/**
 * Kontroler widoku dodawania użytkownika.
 * Odpowiada za dodawanie nowych użytkowników do systemu.
 */
public class AddUserViewController {

    private final AlertService alertService;
    private final GenericService<User> userService;

    @FXML
    private TextField loginField;

    @FXML
    private TextField passwordField;

    /**
     * Konstruktor kontrolera widoku dodawania użytkownika.
     * Inicjalizuje usługi potrzebne do zarządzania użytkownikami.
     * Tworzy instancje GenericService dla User oraz AlertService.
     */
    public AddUserViewController() {
        this.userService = new GenericService<>(User.class);
        this.alertService = new AlertService();
    }

    /**
     * Zapisuje nowego użytkownika.
     * Sprawdza poprawność danych i zapisuje je w bazie danych.
     * Wyświetla komunikaty o sukcesie lub błędzie w zależności od wyniku operacji.
     */
    @FXML
    private void saveUser() {
        try {
            String login = loginField.getText();
            String password = passwordField.getText();

            if (login == null || login.trim().isEmpty()) {
                alertService.showErrorAlert("Błąd", "Pole Login nie może być puste!");
                return;
            }

            if (password == null || password.trim().isEmpty()) {
                alertService.showErrorAlert("Błąd", "Pole Hasło nie może być puste!");
                return;
            }

            String hashedPassword = BCrypt.withDefaults().hashToString(12, password.toCharArray());

            User user = new User();
            user.setLogin(login);
            user.setPassword(hashedPassword);
            user.setAdmin(false);

            userService.save(user);

            alertService.showInfoAlert("Sukces", "Pracownik został zapisany: " + user.getLogin());

            UserViewController.setDataChanged(true);

            Stage stage = (Stage) loginField.getScene().getWindow();
            stage.close();
        } catch (Exception e) {
            alertService.showErrorAlert("Błąd", "Nie udało się zapisać pracownika: " + e.getMessage());
        }
    }
}