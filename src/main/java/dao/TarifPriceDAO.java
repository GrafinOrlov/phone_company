package dao;

import model.TarifPrice;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TarifPriceDAO {

    private final Connection connection;

    public TarifPriceDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public TarifPrice insert(TarifPrice tarifPrice) throws SQLException {
        String sql = "INSERT INTO ЦенаТарифа (id_города_куда, время_суток, цена) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, tarifPrice.getId_city_to());
            ps.setString(2, tarifPrice.getTime_of_day());
            ps.setBigDecimal(3, tarifPrice.getPrice());
            ps.executeUpdate();
        }
        return tarifPrice;
    }

    // составной ключ -> город + время суток
    public TarifPrice findByIds(int idCityTo, String timeOfDay) throws SQLException {
        String sql = "SELECT * FROM ЦенаТарифа WHERE id_города_куда = ? AND время_суток = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idCityTo);
            ps.setString(2, timeOfDay);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<TarifPrice> findAll() throws SQLException {
        List<TarifPrice> prices = new ArrayList<>();
        String sql = "SELECT * FROM ЦенаТарифа";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                prices.add(mapRow(rs));
            }
        }
        return prices;
    }

    // здесь UPDATE осмыслен — цена не входит в первичный ключ,
    // ключ (id_города_куда, время_суток) остаётся неизменным

    public void update(TarifPrice tarifPrice) throws SQLException {
        String sql = "UPDATE ЦенаТарифа SET цена = ? WHERE id_города_куда = ? AND время_суток = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setBigDecimal(1, tarifPrice.getPrice());
            ps.setInt(2, tarifPrice.getId_city_to());
            ps.setString(3, tarifPrice.getTime_of_day());
            ps.executeUpdate();
        }
    }

    public void delete(int idCityTo, String timeOfDay) throws SQLException {
        String sql = "DELETE FROM ЦенаТарифа WHERE id_города_куда = ? AND время_суток = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idCityTo);
            ps.setString(2, timeOfDay);
            ps.executeUpdate();
        }
    }

    private TarifPrice mapRow(ResultSet rs) throws SQLException {
        TarifPrice tarifPrice = new TarifPrice();
        tarifPrice.setId_city_to(rs.getInt("id_города_куда"));
        tarifPrice.setTime_of_day(rs.getString("время_суток"));
        tarifPrice.setPrice(rs.getBigDecimal("цена"));
        return tarifPrice;
    }
}