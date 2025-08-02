package org.example.controller;

import at.favre.lib.crypto.bcrypt.BCrypt;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.example.model.User;
import org.example.service.AlertService;
import org.example.service.HibernateService;
import org.example.service.StageService;
import org.hibernate.Session;

/**
 * Kontroler widoku logowania.
 * Odpowiada za uwierzytelnianie użytkowników oraz przełączanie widoków po zalogowaniu.
 */
public class LoginViewController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    private final AlertService alertService = new AlertService();

    /**
     * Inicjalizuje widok logowania.
     * Ustawia obsługę klawisza Enter dla pola hasła, aby umożliwić logowanie po naciśnięciu Enter.
     * Metoda jest wywoływana automatycznie po załadowaniu FXML.
     */
    @FXML
    public void initialize() {
        passwordField.setOnKeyPressed(this::handleEnterKeyPress);
    }

    /**
     * Obsługuje proces logowania.
     * Sprawdza poprawność danych logowania i przełącza widok na główny, jeśli dane są poprawne.
     * Wyświetla komunikat o błędzie, jeśli login lub hasło są puste.
     */
    @FXML
    protected void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            alertService.showErrorAlert("Błąd", "Login i hasło nie mogą być puste.");
            return;
        }

        boolean isAuthenticated = authenticate(username, password);

        if (isAuthenticated) {
            switchToMainMenuPage();
        } else {
            alertService.showErrorAlert("Błąd", "Nieprawidłowe dane logowania.");
        }
    }

    /**
     * Obsługuje naciśnięcie klawisza Enter w polu hasła.
     * Wywołuje metodę logowania, gdy użytkownik naciśnie klawisz Enter.
     * @param event Zdarzenie naciśnięcia klawisza.
     */
    private void handleEnterKeyPress(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleLogin();
        }
    }

    /**
     * Uwierzytelnia użytkownika na podstawie loginu i hasła.
     * Sprawdza, czy podane dane logowania są poprawne, porównując hasło z hasłem w bazie danych.
     * @param username Login użytkownika.
     * @param password Hasło użytkownika.
     * @return true, jeśli uwierzytelnianie zakończyło się sukcesem, w przeciwnym razie false.
     */
    public boolean authenticate(String username, String password) {
        try (Session session = HibernateService.getSessionFactory().openSession()) {
            session.beginTransaction();

            String hql = "FROM User WHERE login = :username";
            User user = session.createQuery(hql, User.class)
                    .setParameter("username", username)
                    .uniqueResult();

            session.getTransaction().commit();

            if (user != null) {
                BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), user.getPassword());
                if(result.verified) {
                    MainViewController.setCurrentUser(user);
                    return true;
                }
            }
        } catch (Exception e) {
            alertService.showErrorAlert("Błąd", "Wystąpił błąd podczas uwierzytelniania użytkownika." + e.getMessage());
        }
        return false;
    }

    /**
     * Przełącza widok na główną stronę menu.
     * Ładuje widok `MainView.fxml` i przełącza scenę.
     * Wyświetla komunikat o błędzie w przypadku niepowodzenia.
     */
    private void switchToMainMenuPage() {
        try {
            StageService.switchScene("MainView.fxml");
        } catch (Exception e) {
            alertService.showErrorAlert("Błąd", "Nie udało się przełączyć na widok główny." + e.getMessage());
        }
    }
}