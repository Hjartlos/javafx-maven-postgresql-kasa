package org.example.service;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.App;
import java.io.IOException;
import java.net.URL;
import java.util.Objects;

import static org.example.App.primaryStage;

/**
 * Usługa pomocnicza do zarządzania etapami i oknami JavaFX.
 * Udostępnia metody do przełączania scen i otwierania okien dialogowych.
 */
public class StageService {

    /**
     * Przełącza scenę w głównym etapie aplikacji.
     * Ładuje nową scenę z pliku FXML i ustawia ją jako główną scenę.
     *
     * @param fxmlFile ścieżka do pliku FXML sceny.
     * @throws Exception wyjątek, jeśli wystąpi błąd podczas przełączania sceny.
     *                   Może to być błąd ładowania pliku FXML lub inny błąd inicjalizacji.
     */
    public static void switchScene(String fxmlFile) throws Exception {
        Parent root = FXMLLoader.load(Objects.requireNonNull(App.class.getResource("/view/" + fxmlFile)));
        primaryStage.getScene().setRoot(root);
    }

    /**
     * Ładuje i zwraca obiekt Pane z pliku FXML.
     * Używane do dynamicznego ładowania zawartości w aplikacji.
     *
     * @param fxmlFile ścieżka do pliku FXML.
     * @return załadowana strona lub null, jeśli nie udało się załadować pliku.
     */
    public static Pane getPage(String fxmlFile) {
        try {
            URL fileUrl = App.class.getResource("/view/" + fxmlFile);
            if (fileUrl == null) {
                throw new java.io.FileNotFoundException("Nie odnalazłem pliku: " + fxmlFile);
            }
            FXMLLoader loader = new FXMLLoader(fileUrl);
            return loader.load();
        } catch (IOException e) {
            System.out.printf("Nie można załadować pliku: %s\n", fxmlFile);
        }
        return null;
    }

    /**
     * Otwiera okno dialogowe z pliku FXML.
     * Tworzy nowe okno dialogowe i ustawia jego właściwości.
     *
     * @param fxmlFile ścieżka do pliku FXML.
     * @param title tytuł okna dialogowego.
     */
    public void openDialog(String fxmlFile, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/" + fxmlFile));

            Parent root = loader.load();

            // Utwórz nowe okno
            Stage dialogStage = new Stage();
            dialogStage.setResizable(false);
            dialogStage.setTitle(title);
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setScene(new Scene(root));
            dialogStage.showAndWait();
        } catch (Exception e) {
            System.err.println("Błąd podczas otwierania okna dialogowego: " + e.getMessage());
        }
    }
}