package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import model.User;
import util.SessionManager;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class MainMenuController implements Initializable {

    @FXML
    private Label welcomeLabel;

    @FXML
    private Button userManagementButton;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        User current = SessionManager.getCurrentUser();
        welcomeLabel.setText("Добро пожаловать, " + current.getFIO() + " (" + current.getRole() + ")");

        // пункт меню "Управление пользователями" виден только администраторам
        boolean isAdmin = "ADMIN".equals(current.getRole());
        userManagementButton.setVisible(isAdmin);
        userManagementButton.setManaged(isAdmin);
    }

    @FXML
    private void openAbonents() {
        switchScene("/view/abonents.fxml", "Абоненты");
    }

    @FXML
    private void openCalls() {
        switchScene("/view/calls.fxml", "Звонки");
    }

    @FXML
    private void openCities() {
        switchScene("/view/cities.fxml", "Города");
    }

    @FXML
    private void openTariffs() {
        switchScene("/view/tariffs.fxml", "Тарифы");
    }

    @FXML
    private void openProfile() {
        switchScene("/view/profile.fxml", "Мои данные");
    }

    @FXML
    private void openUserManagement() {
        switchScene("/view/user_management.fxml", "Управление пользователями");
    }

    @FXML
    private void handleLogout() {
        SessionManager.logout();
        switchScene("/view/login.fxml", "Вход в систему");
    }

    private void switchScene(String fxmlPath, String title) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(title);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
