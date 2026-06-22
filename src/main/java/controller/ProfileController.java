package controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import model.User;
import dao.UserDAO;
import util.PasswordUtil;
import util.SessionManager;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class ProfileController implements Initializable {

    @FXML
    private TextField fioField;

    @FXML
    private TextField loginField;

    @FXML
    private PasswordField currentPasswordField;

    @FXML
    private PasswordField newPasswordField;

    @FXML
    private PasswordField confirmNewPasswordField;

    @FXML
    private Label messageLabel;

    private User currentUser;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // экран только что загрузился — подставляем текущие данные пользователя
        currentUser = SessionManager.getCurrentUser();
        fioField.setText(currentUser.getFIO());
        loginField.setText(currentUser.getLogin());
    }

    @FXML
    private void handleSave() {
        String newFio = fioField.getText();
        String newLogin = loginField.getText();
        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirmNewPassword = confirmNewPasswordField.getText();

        if (newFio.isEmpty() || newLogin.isEmpty()) {
            showError("ФИО и логин не могут быть пустыми");
            return;
        }

        try {
            UserDAO userDAO = new UserDAO();

            // если логин меняется — проверяем что он не занят кем-то другим
            if (!newLogin.equals(currentUser.getLogin())) {
                User existing = userDAO.findByLogin(newLogin);
                if (existing != null && existing.getId_user() != currentUser.getId_user()) {
                    showError("Этот логин уже занят");
                    return;
                }
            }

            // меняем пароль только если новый пароль введён
            if (!newPassword.isEmpty()) {
                if (currentPassword.isEmpty()) {
                    showError("Введите текущий пароль для смены пароля");
                    return;
                }

                boolean currentPasswordCorrect =
                        PasswordUtil.checkPassword(currentPassword, currentUser.getHash_password());
                if (!currentPasswordCorrect) {
                    showError("Текущий пароль введён неверно");
                    return;
                }

                if (!newPassword.equals(confirmNewPassword)) {
                    showError("Новые пароли не совпадают");
                    return;
                }

                if (!PasswordUtil.isStrongPassword(newPassword)) {
                    showError("Новый пароль слишком простой: нужно 8+ символов, цифра, заглавная буква, спецсимвол");
                    return;
                }

                currentUser.setHash_password(PasswordUtil.hashPassword(newPassword));
            }

            currentUser.setFIO(newFio);
            currentUser.setLogin(newLogin);
            // роль НЕ меняем — пользователь не может повысить себя сам

            userDAO.update(currentUser);
            SessionManager.setCurrentUser(currentUser); // обновляем сессию

            showSuccess("Данные успешно сохранены");
            currentPasswordField.clear();
            newPasswordField.clear();
            confirmNewPasswordField.clear();

        } catch (SQLException e) {
            showError("Ошибка подключения к базе данных");
            e.printStackTrace();
        }
    }

    @FXML
    private void goBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/main_menu.fxml"));
            Stage stage = (Stage) fioField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Главное меню");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showError(String text) {
        messageLabel.setTextFill(Color.RED);
        messageLabel.setText(text);
    }

    private void showSuccess(String text) {
        messageLabel.setTextFill(Color.GREEN);
        messageLabel.setText(text);
    }
}