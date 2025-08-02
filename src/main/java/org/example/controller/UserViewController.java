package org.example.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.model.User;
import org.example.service.*;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Kontroler widoku użytkowników.
 * Odpowiada za zarządzanie tabelą użytkowników oraz wykresem kołowym.
 * Zapewnia metody do dodawania, edytowania i usuwania użytkowników.
 */
public class UserViewController {

    private final StageService stageService;
    private final GenericService<User> userService;
    private final AlertService alertService;

    @FXML
    private TableView<User> userTable;

    @FXML
    private TableColumn<User, Integer> idColumn;

    @FXML
    private TableColumn<User, String> loginColumn;

    @FXML
    private TableColumn<User, String> adminColumn;

    @FXML
    private PieChart employeeChart;

    private static boolean dataChanged;

    /**
     * Konstruktor kontrolera widoku użytkowników.
     * Inicjalizuje usługi potrzebne do zarządzania użytkownikami.
     * Tworzy instancje StageService, GenericService i AlertService.
     */
    public UserViewController() {
        this.userService = new GenericService<>(User.class);
        this.stageService = new StageService();
        this.alertService = new AlertService();
    }

    /**
     * Inicjalizuje widok użytkowników.
     * Ustawia kolumny tabeli oraz ładuje dane użytkowników.
     * Wywoływana automatycznie po załadowaniu FXML.
     */
    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        loginColumn.setCellValueFactory(new PropertyValueFactory<>("login"));
        adminColumn.setCellValueFactory(data -> {
            boolean isAdmin = data.getValue().getAdmin();
            String adminText = isAdmin ? "Posiada" : "Nie posiada";
            return new javafx.beans.property.SimpleStringProperty(adminText);
        });

        loadUserTable();
        updatePieChart();
    }

    /**
     * Ładuje dane użytkowników do tabeli.
     * Sortuje użytkowników przed wyświetleniem.
     * Pobiera listę użytkowników z serwisu i ustawia ją w tabeli.
     */
    private void loadUserTable() {
        List<User> userList = userService.getAll()
                .stream()
                .sorted(Comparator.comparing(User::getId))
                .collect(Collectors.toList());
        ObservableList<User> observableUserList = FXCollections.observableArrayList(userList);
        userTable.setItems(observableUserList);
    }

    /**
     * Dodaje nowego użytkownika.
     * Otwiera okno dialogowe do dodawania użytkownika.
     * Po dodaniu użytkownika, odświeża tabelę i wykres kołowy.
     */
    public void addUser() {
        stageService.openDialog("AddUserView.fxml", "Dodaj pracownika");
        if(dataChanged){
            loadUserTable();
            updatePieChart();
            dataChanged = false;
        }
    }

    /**
     * Edytuje wybranego użytkownika.
     * Otwiera okno dialogowe do edycji użytkownika.
     * Po edycji użytkownika, odświeża tabelę i wykres kołowy.
     */
    public void editUser() {
        User selectedCashier = userTable.getSelectionModel().getSelectedItem();
        if (selectedCashier == null) {
            alertService.showErrorAlert("Błąd", "Nie wybrano pracownika do edycji");
        } else {
            EditUserViewController.setUserForEdit(selectedCashier);
            stageService.openDialog("EditUserView.fxml", "Edytuj pracownika");
            if(dataChanged){
                loadUserTable();
                updatePieChart();
                dataChanged = false;
            }
        }
    }

    /**
     * Usuwa wybranego użytkownika.
     * Wyświetla komunikaty o sukcesie lub błędzie.
     * Po usunięciu użytkownika, odświeża tabelę i wykres kołowy.
     */
    @FXML
    public void removeUser() {
        User selectedUser = userTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            alertService.showErrorAlert("Błąd", "Nie wybrano pracownika do usunięcia");
            return;
        }
        if ("admin".equals(selectedUser.getLogin())) {
            alertService.showErrorAlert("Błąd", "Nie można usunąć głównego konta administratora");
            return;
        }
        try {
            userService.delete(selectedUser);
            alertService.showInfoAlert("Sukces", "Pracownik usunięty: " + selectedUser.getLogin());

            if (MainViewController.getCurrentUser().getId().equals(selectedUser.getId())) {
                StageService.switchScene("LoginView.fxml");
            } else {
                loadUserTable();
                updatePieChart();
            }
        } catch (Exception e) {
            alertService.showErrorAlert("Błąd", "Nie udało się usunąć pracownika: " + e.getMessage());
        }
    }

    /**
     * Aktualizuje dane wykresu kołowego.
     * Oblicza liczbę administratorów i pracowników.
     * Ustawia dane wykresu na podstawie listy użytkowników.
     */
    private void updatePieChart() {
        List<User> users = userTable.getItems();
        long totalAdmins = users.stream().filter(User::getAdmin).count();
        long totalUsers = users.size() - totalAdmins;

        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList(
                new PieChart.Data("Administratorzy", totalAdmins),
                new PieChart.Data("Pracownicy", totalUsers)
        );
        employeeChart.setData(chartData);
        employeeChart.setLabelsVisible(true);
    }

    /**
     * Ustawia flagę zmiany danych.
     * @param dataChanged Flaga zmiany danych.
     * Używana do odświeżania tabeli i wykresu po dodaniu lub edycji użytkownika.
     */
    public static void setDataChanged(boolean dataChanged) {
        UserViewController.dataChanged = dataChanged;
    }
}