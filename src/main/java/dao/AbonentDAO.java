package dao;

import model.Abonent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AbonentDAO {

    private final Connection connection;

    public AbonentDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public Abonent insert(Abonent abonent) throws SQLException {
        String sql = "INSERT INTO Абонент (Телефонная_точка, ИНН, расчетный_счет, название_организации, id_города) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, abonent.getPhone_spot());
            ps.setString(2, abonent.getInn());
            ps.setString(3, abonent.getAccount_number());
            ps.setString(4, abonent.getOrganisation_name());
            ps.setInt(5, abonent.getId_city());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    abonent.setId_abonent(keys.getInt(1));
                }
            }
        }
        return abonent;
    }

    public Abonent findById(int id) throws SQLException {
        String sql = "SELECT * FROM Абонент WHERE id_абонента = ?";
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

    public List<Abonent> findAll() throws SQLException {
        List<Abonent> abonents = new ArrayList<>();
        String sql = "SELECT * FROM Абонент";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                abonents.add(mapRow(rs));
            }
        }
        return abonents;
    }

    public void update(Abonent abonent) throws SQLException {
        String sql = "UPDATE Абонент SET Телефонная_точка = ?, ИНН = ?, расчетный_счет = ?, " +
                "название_организации = ?, id_города = ? WHERE id_абонента = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, abonent.getPhone_spot());
            ps.setString(2, abonent.getInn());
            ps.setString(3, abonent.getAccount_number());
            ps.setString(4, abonent.getOrganisation_name());
            ps.setInt(5, abonent.getId_city());
            ps.setInt(6, abonent.getId_abonent());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM Абонент WHERE id_абонента = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Abonent mapRow(ResultSet rs) throws SQLException {
        Abonent abonent = new Abonent();
        abonent.setId_abonent(rs.getInt("id_абонента"));
        abonent.setPhone_spot(rs.getString("Телефонная_точка"));
        abonent.setInn(rs.getString("ИНН"));
        abonent.setAccount_number(rs.getString("расчетный_счет"));
        abonent.setOrganisation_name(rs.getString("название_организации"));
        abonent.setId_city(rs.getInt("id_города"));
        return abonent;
    }
}