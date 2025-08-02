package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;

/**
 * Główna klasa aplikacji JavaFX.
 * Inicjalizuje i wyświetla główny etap aplikacji.
 * Odpowiada za uruchomienie interfejsu użytkownika.
 */
public class App extends Application {

    /**
     * Punkt wejścia aplikacji JavaFX.
     * Uruchamia aplikację poprzez wywołanie metody launch.
     *
     * @param args argumenty przekazane do wiersza poleceń.
     *             Mogą być używane do konfiguracji aplikacji.
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Główny etap aplikacji.
     * Przechowuje referencję do głównego okna aplikacji.
     */
    public static Stage primaryStage;

    /**
     * Inicjalizuje i wyświetla główny etap aplikacji.
     * Ładuje widok logowania z pliku FXML i ustawia scenę.
     *
     * @param stage główny etap aplikacji.
     *              Przekazywany przez platformę JavaFX.
     * @throws Exception wyjątek, jeśli wystąpi błąd podczas inicjalizacji etapu.
     *                   Może to być błąd ładowania pliku FXML lub inny błąd inicjalizacji.
     */
    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/view/LoginView.fxml")));
        primaryStage.setScene(new Scene(root));
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(800);
        primaryStage.setTitle("Kasa fiskalna");
        primaryStage.show();
    }

}