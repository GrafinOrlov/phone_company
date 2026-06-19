package dao;

import model.Direction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DirectionDAO {

    private final Connection connection;

    public DirectionDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public Direction insert(Direction direction) throws SQLException {
        String sql = "INSERT INTO Направление (id_города_откуда, id_города_куда) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, direction.getId_city_from());
            ps.setInt(2, direction.getId_city_to());
            ps.executeUpdate();
        }
        return direction;
    }

    // составной ключ -> два параметра вместо одного id
    public Direction findByIds(int idFrom, int idTo) throws SQLException {
        String sql = "SELECT * FROM Направление WHERE id_города_откуда = ? AND id_города_куда = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idFrom);
            ps.setInt(2, idTo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Direction> findAll() throws SQLException {
        List<Direction> directions = new ArrayList<>();
        String sql = "SELECT * FROM Направление";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                directions.add(mapRow(rs));
            }
        }
        return directions;
    }

    // UPDATE здесь не нужен: оба поля — часть первичного ключа,
    // изменить их означало бы создать другую запись. При необходимости
    // "изменения" связи нужно удалить старую и вставить новую.

    public void delete(int idFrom, int idTo) throws SQLException {
        String sql = "DELETE FROM Направление WHERE id_города_откуда = ? AND id_города_куда = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idFrom);
            ps.setInt(2, idTo);
            ps.executeUpdate();
        }
    }

    private Direction mapRow(ResultSet rs) throws SQLException {
        Direction direction = new Direction();
        direction.setId_city_from(rs.getInt("id_города_откуда"));
        direction.setId_city_to(rs.getInt("id_города_куда"));
        return direction;
    }
}