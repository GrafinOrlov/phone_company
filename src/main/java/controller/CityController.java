package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import model.City;
import dao.CityDAO;
import util.SessionManager;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class CityController implements Initializable {

    @FXML private TableView<City> cityTable;
    @FXML private TableColumn<City, Integer> idColumn;
    @FXML private TableColumn<City, String> nameColumn;
    @FXML private TableColumn<City, Void> actionColumn;
    @FXML private TextField nameField;
    @FXML private Button addButton;
    @FXML private Label messageLabel;

    private final CityDAO cityDAO = new CityDAO();
    private City editingCity;

    private void applyRoleRestrictions() {
        boolean isAdmin = "ADMIN".equals(SessionManager.getCurrentUser().getRole());
        actionColumn.setVisible(isAdmin);
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id_city"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));

        addDeleteButton();
        loadCities();

        cityTable.setRowFactory(tv -> {
            TableRow<City> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if ("ADMIN".equals(SessionManager.getCurrentUser().getRole())
                        && event.getClickCount() == 2
                        && !row.isEmpty()
                        && event.getButton() == MouseButton.PRIMARY) {
                    startEditing(row.getItem());
                }
            });
            return row;
        });

        applyRoleRestrictions();
    }



    private void startEditing(City city) {
        editingCity = city;
        nameField.setText(city.getName());
        addButton.setText("Сохранить изменения");
        showInfo("Редактирование города: " + city.getName());
    }

    private void cancelEditing() {
        editingCity = null;
        nameField.clear();
        addButton.setText("Добавить");
    }

    private void loadCities() {
        try {
            ObservableList<City> cities = FXCollections.observableArrayList(cityDAO.findAll());
            cityTable.setItems(cities);
        } catch (SQLException e) {
            showError("Ошибка загрузки городов");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAdd() {
        String name = nameField.getText();
        if (name == null || name.trim().isEmpty()) {
            showError("Введите название города");
            return;
        }
        try {
            if (editingCity == null) {
                City city = new City();
                city.setName(name.trim());
                cityDAO.insert(city);
                showSuccess("Город добавлен");
            } else {
                editingCity.setName(name.trim());
                cityDAO.update(editingCity);
                showSuccess("Город обновлён");
                cancelEditing();
            }
            nameField.clear();
            loadCities();
        } catch (SQLException e) {
            showError("Ошибка сохранения: возможно, такое название уже существует");
            e.printStackTrace();
        }
    }

    private void addDeleteButton() {
        actionColumn.setCellFactory(column -> new TableCell<City, Void>() {
            private final Button deleteButton = new Button("Удалить");
            {
                deleteButton.setOnAction(event -> {
                    City city = getTableView().getItems().get(getIndex());
                    handleDelete(city);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteButton);
            }
        });
    }

    private void handleDelete(City city) {
        try {
            cityDAO.delete(city.getId_city());
            showSuccess("Город удалён");
            if (editingCity != null && editingCity.getId_city() == city.getId_city()) {
                cancelEditing();
            }
            loadCities();
        } catch (SQLException e) {
            showError("Невозможно удалить: город используется в абонентах/тарифах");
            e.printStackTrace();
        }
    }

    @FXML
    private void goBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/main_menu.fxml"));
            Stage stage = (Stage) nameField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Главное меню");
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void showError(String t) { messageLabel.setTextFill(Color.RED); messageLabel.setText(t); }
    private void showSuccess(String t) { messageLabel.setTextFill(Color.GREEN); messageLabel.setText(t); }
    private void showInfo(String t) { messageLabel.setTextFill(Color.DARKBLUE); messageLabel.setText(t); }
}