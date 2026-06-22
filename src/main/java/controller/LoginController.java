package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.User;
import dao.UserDAO;
import util.PasswordUtil;
import util.SessionManager;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {

    @FXML
    private TextField loginField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private void handleLogin() {
        String login = loginField.getText();
        String password = passwordField.getText();

        if (login.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Заполните логин и пароль");
            return;
        }

        try {
            UserDAO userDAO = new UserDAO();
            User user = userDAO.findByLogin(login);

            if (user == null) {
                errorLabel.setText("Неверный логин или пароль");
                return;
            }

            boolean passwordMatches = PasswordUtil.checkPassword(password, user.getHash_password());

            if (!passwordMatches) {
                errorLabel.setText("Неверный логин или пароль");
                return;
            }

            SessionManager.setCurrentUser(user);
            errorLabel.setText("");

    // переход на главное меню
            Parent root = FXMLLoader.load(getClass().getResource("/view/main_menu.fxml"));
            Stage stage = (Stage) loginField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Главное меню");

            SessionManager.setCurrentUser(user);
            errorLabel.setText("");
            // тут дальше будет переход на главный экран приложения

        } catch (SQLException e) {
            errorLabel.setText("Ошибка подключения к базе данных");
            e.printStackTrace();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    private void goToRegister() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/register.fxml"));
            Stage stage = (Stage) loginField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Регистрация");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}