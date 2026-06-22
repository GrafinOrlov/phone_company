package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import model.Abonent;
import model.Call;
import model.TarifPrice;
import dao.AbonentDAO;
import dao.CallDAO;
import dao.TarifPriceDAO;
import util.SessionManager;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class CallController implements Initializable {

    @FXML private TableView<Call> callTable;
    @FXML private TableColumn<Call, String> callerColumn;
    @FXML private TableColumn<Call, String> receiverColumn;
    @FXML private TableColumn<Call, String> dateColumn;
    @FXML private TableColumn<Call, String> startTimeColumn;
    @FXML private TableColumn<Call, Integer> durationColumn;
    @FXML private TableColumn<Call, String> timeOfDayColumn;
    @FXML private TableColumn<Call, BigDecimal> priceColumn;
    @FXML private TableColumn<Call, Void> actionColumn;

    @FXML private ComboBox<Abonent> callerComboBox;
    @FXML private ComboBox<Abonent> receiverComboBox;
    @FXML private DatePicker datePicker;
    @FXML private TextField startTimeField;
    @FXML private TextField durationField;
    @FXML private ComboBox<String> timeOfDayComboBox;
    @FXML private Button addButton;
    @FXML private Label messageLabel;

    private final CallDAO callDAO = new CallDAO();
    private final AbonentDAO abonentDAO = new AbonentDAO();
    private final TarifPriceDAO tarifPriceDAO = new TarifPriceDAO();

    private Map<Integer, String> abonentNames;
    private List<Abonent> abonents;
    private Call editingCall;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        timeOfDayComboBox.setItems(FXCollections.observableArrayList("день", "ночь"));

        callerColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        abonentNames == null ? "—" : abonentNames.getOrDefault(data.getValue().getId_abonent_calling(), "—")));
        receiverColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        abonentNames == null ? "—" : abonentNames.getOrDefault(data.getValue().getId_abonent_accepting(), "—")));
        dateColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getDate().toString()));
        startTimeColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getStart_time().toString()));
        durationColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getDuration_min()));
        timeOfDayColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getTime_of_day()));
        priceColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getPrice()));

        addDeleteButton();
        loadAbonentsIntoComboBoxes();
        loadCalls();

        callTable.setRowFactory(tv -> {
            TableRow<Call> row = new TableRow<>();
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



    private void startEditing(Call call) {
        editingCall = call;
        abonents.stream()
                .filter(a -> a.getId_abonent() == call.getId_abonent_calling())
                .findFirst().ifPresent(callerComboBox::setValue);
        abonents.stream()
                .filter(a -> a.getId_abonent() == call.getId_abonent_accepting())
                .findFirst().ifPresent(receiverComboBox::setValue);
        datePicker.setValue(call.getDate());
        startTimeField.setText(call.getStart_time().toString());
        durationField.setText(String.valueOf(call.getDuration_min()));
        timeOfDayComboBox.setValue(call.getTime_of_day());
        addButton.setText("Сохранить изменения");
        showInfo("Редактирование звонка #" + call.getId_call());
    }

    private void cancelEditing() {
        editingCall = null;
        clearFields();
        addButton.setText("Добавить звонок");
    }

    private void loadAbonentsIntoComboBoxes() {
        try {
            abonents = abonentDAO.findAll();
            abonentNames = abonents.stream()
                    .collect(Collectors.toMap(Abonent::getId_abonent, Abonent::getOrganisation_name));

            javafx.util.StringConverter<Abonent> converter = new javafx.util.StringConverter<Abonent>() {
                @Override public String toString(Abonent a) { return a == null ? "" : a.getOrganisation_name(); }
                @Override public Abonent fromString(String s) { return null; }
            };

            callerComboBox.setItems(FXCollections.observableArrayList(abonents));
            callerComboBox.setConverter(converter);
            receiverComboBox.setItems(FXCollections.observableArrayList(abonents));
            receiverComboBox.setConverter(converter);
        } catch (SQLException e) {
            showError("Ошибка загрузки абонентов");
            e.printStackTrace();
        }
    }

    private void applyRoleRestrictions() {
        boolean isAdmin = "ADMIN".equals(SessionManager.getCurrentUser().getRole());
        actionColumn.setVisible(isAdmin);
    }

    private void loadCalls() {
        try {
            callTable.setItems(FXCollections.observableArrayList(callDAO.findAll()));
        } catch (SQLException e) {
            showError("Ошибка загрузки звонков");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAdd() {
        Abonent caller = callerComboBox.getValue();
        Abonent receiver = receiverComboBox.getValue();
        LocalDate date = datePicker.getValue();
        String startTimeText = startTimeField.getText();
        String durationText = durationField.getText();
        String timeOfDay = timeOfDayComboBox.getValue();

        if (caller == null || receiver == null || date == null
                || isEmpty(startTimeText) || isEmpty(durationText) || timeOfDay == null) {
            showError("Заполните все поля");
            return;
        }


        if (caller.getId_abonent() == receiver.getId_abonent()) {
            showError("Звонящий и принимающий не могут быть одним абонентом");
            return;
        }

        LocalTime startTime;
        try {
            startTime = LocalTime.parse(startTimeText.trim());
        } catch (DateTimeParseException e) {
            showError("Время начала введите в формате ЧЧ:ММ, например 14:30");
            return;
        }

        int duration;
        try {
            duration = Integer.parseInt(durationText.trim());
            if (duration <= 0) {
                showError("Длительность должна быть положительным числом");
                return;
            }
        } catch (NumberFormatException e) {
            showError("Длительность должна быть целым числом минут");
            return;
        }

        try {
            TarifPrice tarif = tarifPriceDAO.findByIds(receiver.getId_city(), timeOfDay);
            if (tarif == null) {
                showError("Для города принимающего абонента не задан тариф на это время суток");
                return;
            }

            BigDecimal price = tarif.getPrice().multiply(BigDecimal.valueOf(duration));

            if (editingCall == null) {
                Call call = new Call();
                call.setId_abonent_calling(caller.getId_abonent());
                call.setId_abonent_accepting(receiver.getId_abonent());
                call.setDate(date);
                call.setStart_time(startTime);
                call.setDuration_min(duration);
                call.setTime_of_day(timeOfDay);
                call.setPrice(price);
                callDAO.insert(call);
                showSuccess("Звонок добавлен, стоимость: " + price + " руб.");
            } else {
                editingCall.setId_abonent_calling(caller.getId_abonent());
                editingCall.setId_abonent_accepting(receiver.getId_abonent());
                editingCall.setDate(date);
                editingCall.setStart_time(startTime);
                editingCall.setDuration_min(duration);
                editingCall.setTime_of_day(timeOfDay);
                editingCall.setPrice(price);
                callDAO.update(editingCall);
                showSuccess("Звонок обновлён, новая стоимость: " + price + " руб.");
                cancelEditing();
            }
            loadCalls();
        } catch (SQLException e) {
            showError("Ошибка сохранения: проверьте направление связи между городами");
            e.printStackTrace();
        }
    }

    private void addDeleteButton() {
        actionColumn.setCellFactory(column -> new TableCell<Call, Void>() {
            private final Button deleteButton = new Button("Удалить");
            {
                deleteButton.setOnAction(event -> {
                    Call call = getTableView().getItems().get(getIndex());
                    handleDelete(call);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteButton);
            }
        });
    }


    private void handleDelete(Call call) {
        try {
            callDAO.delete(call.getId_call());
            showSuccess("Звонок удалён");
            if (editingCall != null && editingCall.getId_call() == call.getId_call()) {
                cancelEditing();
            }
            loadCalls();
        } catch (SQLException e) {
            showError("Ошибка удаления звонка");
            e.printStackTrace();
        }
    }

    private void clearFields() {
        callerComboBox.setValue(null);
        receiverComboBox.setValue(null);
        datePicker.setValue(null);
        startTimeField.clear();
        durationField.clear();
        timeOfDayComboBox.setValue(null);
    }

    private boolean isEmpty(String s) { return s == null || s.trim().isEmpty(); }

    @FXML
    private void goBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/main_menu.fxml"));
            Stage stage = (Stage) startTimeField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Главное меню");
        } catch (IOException e) { e.printStackTrace(); }
    }


    private void showError(String t) { messageLabel.setTextFill(Color.RED); messageLabel.setText(t); }
    private void showSuccess(String t) { messageLabel.setTextFill(Color.GREEN); messageLabel.setText(t); }
    private void showInfo(String t) { messageLabel.setTextFill(Color.DARKBLUE); messageLabel.setText(t); }
}