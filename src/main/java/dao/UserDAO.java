package dao;

import model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    private final Connection connection;

    public UserDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public User insert(User user) throws SQLException {
        String sql = "INSERT INTO Пользователь (логин, хеш_пароля, ФИО, роль) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getLogin());
            ps.setString(2, user.getHash_password());
            ps.setString(3, user.getFIO());
            ps.setString(4, user.getRole());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setId_user(keys.getInt(1));
                }
            }
        }
        return user;
    }

    public User findById(int id) throws SQLException {
        String sql = "SELECT * FROM Пользователь WHERE id_пользователя = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    // Понадобится для авторизации — поиск пользователя по логину
    public User findByLogin(String login) throws SQLException {
        String sql = "SELECT * FROM Пользователь WHERE логин = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<User> findAll() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM Пользователь";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(mapRow(rs));
            }
        }
        return users;
    }

    public void update(User user) throws SQLException {
        String sql = "UPDATE Пользователь SET логин = ?, хеш_пароля = ?, ФИО = ?, роль = ? WHERE id_пользователя = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, user.getLogin());
            ps.setString(2, user.getHash_password());
            ps.setString(3, user.getFIO());
            ps.setString(4, user.getRole());
            ps.setInt(5, user.getId_user());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM Пользователь WHERE id_пользователя = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId_user(rs.getInt("id_пользователя"));
        user.setLogin(rs.getString("логин"));
        user.setHash_password(rs.getString("хеш_пароля"));
        user.setFIO(rs.getString("ФИО"));
        user.setRole(rs.getString("роль"));
        return user;
    }
}