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

import java.io.IOException;
import java.sql.SQLException;

public class RegisterController {

    @FXML
    private TextField fioField;

    @FXML
    private TextField loginField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private Label errorLabel;

    @FXML
    private void handleRegister() {
        String fio = fioField.getText();
        String login = loginField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (fio.isEmpty() || login.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Заполните все поля");
            return;
        }

        if (!password.equals(confirmPassword)) {
            errorLabel.setText("Пароли не совпадают");
            return;
        }

        if (!PasswordUtil.isStrongPassword(password)) {
            errorLabel.setText("Пароль слишком простой: нужно 8+ символов, цифра, заглавная буква, спецсимвол");
            return;
        }

        try {
            UserDAO userDAO = new UserDAO();

            // проверяем что такой логин ещё не занят
            User existing = userDAO.findByLogin(login);
            if (existing != null) {
                errorLabel.setText("Этот логин уже занят");
                return;
            }

            User newUser = new User();
            newUser.setFIO(fio);
            newUser.setLogin(login);
            newUser.setHash_password(PasswordUtil.hashPassword(password));
            newUser.setRole("OPERATOR"); // по умолчанию всегда оператор

            userDAO.insert(newUser);

            errorLabel.setTextFill(javafx.scene.paint.Color.GREEN);
            errorLabel.setText("Регистрация успешна! Теперь можно войти.");

        } catch (SQLException e) {
            errorLabel.setText("Ошибка подключения к базе данных");
            e.printStackTrace();
        }
    }

    @FXML
    private void goToLogin() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/login.fxml"));
            Stage stage = (Stage) loginField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Вход в систему");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}