package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import model.User;
import dao.UserDAO;
import util.SessionManager;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class UserManagementController implements Initializable {

    @FXML
    private TableView<User> userTable;

    @FXML
    private TableColumn<User, String> fioColumn;

    @FXML
    private TableColumn<User, String> loginColumn;

    @FXML
    private TableColumn<User, String> roleColumn;

    @FXML
    private TableColumn<User, Void> actionColumn;

    @FXML
    private Label messageLabel;

    private final UserDAO userDAO = new UserDAO();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // доступ только для ADMIN — защита на уровне контроллера
        User current = SessionManager.getCurrentUser();
        if (current == null || !"ADMIN".equals(current.getRole())) {
            messageLabel.setTextFill(Color.RED);
            messageLabel.setText("Доступ запрещён: только для администраторов");
            userTable.setDisable(true);
            return;
        }

        fioColumn.setCellValueFactory(new PropertyValueFactory<>("FIO"));
        loginColumn.setCellValueFactory(new PropertyValueFactory<>("login"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));

        addActionButtonToTable();
        loadUsers();
    }

    private void loadUsers() {
        try {
            ObservableList<User> users = FXCollections.observableArrayList(userDAO.findAll());
            userTable.setItems(users);
        } catch (SQLException e) {
            messageLabel.setTextFill(Color.RED);
            messageLabel.setText("Ошибка загрузки списка пользователей");
            e.printStackTrace();
        }
    }

    // добавляем кнопку "Сделать админом" / "Сделать оператором" прямо в столбец таблицы
    private void addActionButtonToTable() {
        actionColumn.setCellFactory(column -> new TableCell<User, Void>() {

            private final Button actionButton = new Button();

            {
                actionButton.setOnAction(event -> {
                    User user = getTableView().getItems().get(getIndex());
                    toggleRole(user);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    return;
                }
                User user = getTableView().getItems().get(getIndex());

                // нельзя менять роль самому себе — защита от случайного самопонижения
                User current = SessionManager.getCurrentUser();
                if (user.getId_user() == current.getId_user()) {
                    setGraphic(null);
                    return;
                }

                actionButton.setText("ADMIN".equals(user.getRole())
                        ? "Сделать оператором"
                        : "Сделать админом");
                setGraphic(actionButton);
            }
        });
    }

    private void toggleRole(User user) {
        try {
            String newRole = "ADMIN".equals(user.getRole()) ? "OPERATOR" : "ADMIN";
            user.setRole(newRole);
            userDAO.update(user);

            messageLabel.setTextFill(Color.GREEN);
            messageLabel.setText("Роль пользователя " + user.getFIO() + " изменена на " + newRole);

            userTable.refresh();
        } catch (SQLException e) {
            messageLabel.setTextFill(Color.RED);
            messageLabel.setText("Ошибка обновления роли");
            e.printStackTrace();
        }
    }
}