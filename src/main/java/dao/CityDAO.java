package dao;

import model.City;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CityDAO {

    private final Connection connection;

    public CityDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    // CREATE
    public City insert(City city) throws SQLException {
        String sql = "INSERT INTO Город (название) VALUES (?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, city.getName());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    city.setId_city(keys.getInt(1));
                }
            }
        }
        return city;
    }

    // READ (один по id)
    public City findById(int id) throws SQLException {
        String sql = "SELECT * FROM Город WHERE id_города = ?";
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

    // READ (все)
    public List<City> findAll() throws SQLException {
        List<City> cities = new ArrayList<>();
        String sql = "SELECT * FROM Город";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cities.add(mapRow(rs));
            }
        }
        return cities;
    }

    // Обновление
    public void update(City city) throws SQLException {
        String sql = "UPDATE Город SET название = ? WHERE id_города = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, city.getName());
            ps.setInt(2, city.getId_city());
            ps.executeUpdate();
        }
    }

    // DELETE
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM Город WHERE id_города = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Вспомогательный метод: строка ResultSet в объект City
    private City mapRow(ResultSet rs) throws SQLException {
        City city = new City();
        city.setId_city(rs.getInt("id_города"));
        city.setName(rs.getString("название"));
        return city;
    }
}