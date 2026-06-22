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
import model.Abonent;
import model.City;
import dao.AbonentDAO;
import dao.CityDAO;
import util.SessionManager;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class AbonentController implements Initializable {

    @FXML private TableView<Abonent> abonentTable;
    @FXML private TableColumn<Abonent, String> orgNameColumn;
    @FXML private TableColumn<Abonent, String> phoneColumn;
    @FXML private TableColumn<Abonent, String> innColumn;
    @FXML private TableColumn<Abonent, String> accountColumn;
    @FXML private TableColumn<Abonent, String> cityColumn;
    @FXML private TableColumn<Abonent, Void> actionColumn;

    @FXML private TextField orgNameField;
    @FXML private TextField phoneField;
    @FXML private TextField innField;
    @FXML private TextField accountField;
    @FXML private ComboBox<City> cityComboBox;
    @FXML private Button addButton;
    @FXML private Label messageLabel;

    private final AbonentDAO abonentDAO = new AbonentDAO();
    private final CityDAO cityDAO = new CityDAO();
    private Map<Integer, String> cityNames;
    private List<City> cities;
    private Abonent editingAbonent;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        orgNameColumn.setCellValueFactory(new PropertyValueFactory<>("organisation_name"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone_spot"));
        innColumn.setCellValueFactory(new PropertyValueFactory<>("inn"));
        accountColumn.setCellValueFactory(new PropertyValueFactory<>("account_number"));
        cityColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        cityNames == null ? "—" : cityNames.getOrDefault(data.getValue().getId_city(), "—")));

        addDeleteButton();
        loadCitiesIntoComboBox();
        loadAbonents();

        abonentTable.setRowFactory(tv -> {
            TableRow<Abonent> row = new TableRow<>();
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


    private void startEditing(Abonent abonent) {
        editingAbonent = abonent;
        orgNameField.setText(abonent.getOrganisation_name());
        phoneField.setText(abonent.getPhone_spot());
        innField.setText(abonent.getInn());
        accountField.setText(abonent.getAccount_number());
        cities.stream()
                .filter(c -> c.getId_city() == abonent.getId_city())
                .findFirst()
                .ifPresent(cityComboBox::setValue);
        addButton.setText("Сохранить изменения");
        showInfo("Редактирование: " + abonent.getOrganisation_name());
    }

    private void cancelEditing() {
        editingAbonent = null;
        clearFields();
        addButton.setText("Добавить");
    }

    private void loadCitiesIntoComboBox() {
        try {
            cities = cityDAO.findAll();
            cityNames = cities.stream().collect(Collectors.toMap(City::getId_city, City::getName));
            cityComboBox.setItems(FXCollections.observableArrayList(cities));
            cityComboBox.setConverter(new javafx.util.StringConverter<City>() {
                @Override public String toString(City c) { return c == null ? "" : c.getName(); }
                @Override public City fromString(String s) { return null; }
            });
        } catch (SQLException e) {
            showError("Ошибка загрузки городов");
            e.printStackTrace();
        }
    }

    private void loadAbonents() {
        try {
            abonentTable.setItems(FXCollections.observableArrayList(abonentDAO.findAll()));
        } catch (SQLException e) {
            showError("Ошибка загрузки абонентов");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAdd() {
        String orgName = orgNameField.getText();
        String phone = phoneField.getText();
        String inn = innField.getText();
        String account = accountField.getText();
        City selectedCity = cityComboBox.getValue();

        if (isEmpty(orgName) || isEmpty(phone) || isEmpty(inn) || isEmpty(account) || selectedCity == null) {
            showError("Заполните все поля");
            return;
        }

        if (!inn.matches("\\d{10}")) {
            showError("ИНН должен состоять ровно из 10 цифр");
            return;
        }

        if (!account.matches("\\d{20}")) {
            showError("Расчётный счёт должен состоять ровно из 20 цифр");
            return;
        }

        try {
            if (editingAbonent == null) {
                Abonent abonent = new Abonent();
                abonent.setOrganisation_name(orgName.trim());
                abonent.setPhone_spot(phone.trim());
                abonent.setInn(inn.trim());
                abonent.setAccount_number(account.trim());
                abonent.setId_city(selectedCity.getId_city());
                abonentDAO.insert(abonent);
                showSuccess("Абонент добавлен");
            } else {
                editingAbonent.setOrganisation_name(orgName.trim());
                editingAbonent.setPhone_spot(phone.trim());
                editingAbonent.setInn(inn.trim());
                editingAbonent.setAccount_number(account.trim());
                editingAbonent.setId_city(selectedCity.getId_city());
                abonentDAO.update(editingAbonent);
                showSuccess("Абонент обновлён");
                cancelEditing();
            }
            loadAbonents();
        } catch (SQLException e) {
            showError("Ошибка сохранения: проверьте уникальность ИНН и телефонной точки");
            e.printStackTrace();
        }
    }

    private void addDeleteButton() {
        actionColumn.setCellFactory(column -> new TableCell<Abonent, Void>() {
            private final Button deleteButton = new Button("Удалить");
            {
                deleteButton.setOnAction(event -> {
                    Abonent abonent = getTableView().getItems().get(getIndex());
                    handleDelete(abonent);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteButton);
            }
        });
    }

    private void handleDelete(Abonent abonent) {
        try {
            abonentDAO.delete(abonent.getId_abonent());
            showSuccess("Абонент удалён");
            if (editingAbonent != null && editingAbonent.getId_abonent() == abonent.getId_abonent()) {
                cancelEditing();
            }
            loadAbonents();
        } catch (SQLException e) {
            showError("Невозможно удалить: у абонента есть звонки в истории");
            e.printStackTrace();
        }
    }

    private void clearFields() {
        orgNameField.clear();
        phoneField.clear();
        innField.clear();
        accountField.clear();
        cityComboBox.setValue(null);
    }

    private boolean isEmpty(String s) { return s == null || s.trim().isEmpty(); }

    @FXML
    private void goBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/main_menu.fxml"));
            Stage stage = (Stage) orgNameField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Главное меню");
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void applyRoleRestrictions() {
        boolean isAdmin = "ADMIN".equals(SessionManager.getCurrentUser().getRole());
        actionColumn.setVisible(isAdmin);
    }

    private void showError(String t) { messageLabel.setTextFill(Color.RED); messageLabel.setText(t); }
    private void showSuccess(String t) { messageLabel.setTextFill(Color.GREEN); messageLabel.setText(t); }
    private void showInfo(String t) { messageLabel.setTextFill(Color.DARKBLUE); messageLabel.setText(t); }
}