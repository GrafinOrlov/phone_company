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
import model.TarifPrice;
import dao.CityDAO;
import dao.TarifPriceDAO;
import util.SessionManager;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class TariffController implements Initializable {

    @FXML private TableView<TarifPrice> tariffTable;
    @FXML private TableColumn<TarifPrice, String> cityColumn;
    @FXML private TableColumn<TarifPrice, String> timeColumn;
    @FXML private TableColumn<TarifPrice, BigDecimal> priceColumn;
    @FXML private TableColumn<TarifPrice, Void> actionColumn;
    @FXML private ComboBox<City> cityComboBox;
    @FXML private ComboBox<String> timeOfDayComboBox;
    @FXML private TextField priceField;
    @FXML private Button addButton;
    @FXML private Label messageLabel;

    private final TarifPriceDAO tarifPriceDAO = new TarifPriceDAO();
    private final CityDAO cityDAO = new CityDAO();
    private Map<Integer, String> cityNames;
    private List<City> cities;
    private TarifPrice editingTarif;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        timeOfDayComboBox.setItems(FXCollections.observableArrayList("день", "ночь"));

        cityColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        cityNames == null ? "—" : cityNames.getOrDefault(data.getValue().getId_city_to(), "—")));
        timeColumn.setCellValueFactory(new PropertyValueFactory<>("time_of_day"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));

        addDeleteButton();
        loadCitiesIntoComboBox();
        loadTariffs();

        tariffTable.setRowFactory(tv -> {
            TableRow<TarifPrice> row = new TableRow<>();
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

    private void applyRoleRestrictions() {
        boolean isAdmin = "ADMIN".equals(SessionManager.getCurrentUser().getRole());
        actionColumn.setVisible(isAdmin);
    }

    private void startEditing(TarifPrice tarif) {
        editingTarif = tarif;
        cities.stream()
                .filter(c -> c.getId_city() == tarif.getId_city_to())
                .findFirst()
                .ifPresent(cityComboBox::setValue);
        timeOfDayComboBox.setValue(tarif.getTime_of_day());
        priceField.setText(tarif.getPrice().toString());
        cityComboBox.setDisable(true);
        timeOfDayComboBox.setDisable(true);
        addButton.setText("Сохранить изменения");
        showInfo("Редактирование тарифа: " + cityNames.get(tarif.getId_city_to()) + " / " + tarif.getTime_of_day());
    }

    private void cancelEditing() {
        editingTarif = null;
        cityComboBox.setValue(null);
        timeOfDayComboBox.setValue(null);
        priceField.clear();
        cityComboBox.setDisable(false);
        timeOfDayComboBox.setDisable(false);
        addButton.setText("Добавить");
    }

    private void loadCitiesIntoComboBox() {
        try {
            cities = cityDAO.findAll();
            cityNames = cities.stream().collect(Collectors.toMap(City::getId_city, City::getName));
            cityComboBox.setItems(FXCollections.observableArrayList(cities));
            cityComboBox.setConverter(new javafx.util.StringConverter<City>() {
                @Override public String toString(City city) { return city == null ? "" : city.getName(); }
                @Override public City fromString(String s) { return null; }
            });
        } catch (SQLException e) {
            showError("Ошибка загрузки городов");
            e.printStackTrace();
        }
    }

    private void loadTariffs() {
        try {
            tariffTable.setItems(FXCollections.observableArrayList(tarifPriceDAO.findAll()));
        } catch (SQLException e) {
            showError("Ошибка загрузки тарифов");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAdd() {
        String priceText = priceField.getText();
        if (priceText == null || priceText.trim().isEmpty()) {
            showError("Введите цену");
            return;
        }

        BigDecimal price;
        try {
            price = new BigDecimal(priceText.trim());
        } catch (NumberFormatException e) {
            showError("Цена должна быть числом");
            return;
        }

        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            showError("Цена должна быть положительной");
            return;
        }

        try {
            if (editingTarif == null) {
                City selectedCity = cityComboBox.getValue();
                String timeOfDay = timeOfDayComboBox.getValue();
                if (selectedCity == null || timeOfDay == null) {
                    showError("Выберите город и время суток");
                    return;
                }
                TarifPrice tarif = new TarifPrice();
                tarif.setId_city_to(selectedCity.getId_city());
                tarif.setTime_of_day(timeOfDay);
                tarif.setPrice(price);
                tarifPriceDAO.insert(tarif);
                showSuccess("Тариф добавлен");
            } else {
                editingTarif.setPrice(price);
                tarifPriceDAO.update(editingTarif);
                showSuccess("Тариф обновлён");
                cancelEditing();
            }
            loadTariffs();
        } catch (SQLException e) {
            showError("Ошибка сохранения: тариф для этого города и времени уже существует");
            e.printStackTrace();
        }
    }

    private void addDeleteButton() {
        actionColumn.setCellFactory(column -> new TableCell<TarifPrice, Void>() {
            private final Button deleteButton = new Button("Удалить");
            {
                deleteButton.setOnAction(event -> {
                    TarifPrice tarif = getTableView().getItems().get(getIndex());
                    handleDelete(tarif);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteButton);
            }
        });
    }

    private void handleDelete(TarifPrice tarif) {
        try {
            tarifPriceDAO.delete(tarif.getId_city_to(), tarif.getTime_of_day());
            showSuccess("Тариф удалён");
            if (editingTarif != null
                    && editingTarif.getId_city_to() == tarif.getId_city_to()
                    && editingTarif.getTime_of_day().equals(tarif.getTime_of_day())) {
                cancelEditing();
            }
            loadTariffs();
        } catch (SQLException e) {
            showError("Ошибка удаления тарифа");
            e.printStackTrace();
        }
    }

    @FXML
    private void goBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/main_menu.fxml"));
            Stage stage = (Stage) priceField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Главное меню");
        } catch (IOException e) { e.printStackTrace(); }
    }



    private void showError(String t) { messageLabel.setTextFill(Color.RED); messageLabel.setText(t); }
    private void showSuccess(String t) { messageLabel.setTextFill(Color.GREEN); messageLabel.setText(t); }
    private void showInfo(String t) { messageLabel.setTextFill(Color.DARKBLUE); messageLabel.setText(t); }
}