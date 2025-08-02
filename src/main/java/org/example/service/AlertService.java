package org.example.service;

import javafx.scene.control.Alert;

/**
 * Usługa pomocnicza do wyświetlania alertów w aplikacji.
 * Zapewnia metody do wyświetlania alertów z błędami oraz informacjami.
 */
public class AlertService {

    /**
     * Wyświetla alert z błędem.
     * Tworzy i wyświetla okno dialogowe z komunikatem o błędzie.
     *
     * @param title   tytuł alertu
     * @param message treść alertu
     */
    public void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Wyświetla alert z informacją.
     * Tworzy i wyświetla okno dialogowe z komunikatem informacyjnym.
     *
     * @param title   tytuł alertu
     * @param message treść alertu
     */
    public void showInfoAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}