package dao;

import model.Call;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class CallDAO {

    private final Connection connection;

    public CallDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    // CREATE
    public Call insert(Call call) throws SQLException {
        String sql = "INSERT INTO Звонок (id_абонента_звонящего, id_абонента_принимающего, " +
                "дата, время_начала, длительность_мин, время_суток, стоимость) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, call.getId_abonent_calling());
            ps.setInt(2, call.getId_abonent_accepting());
            ps.setDate(3, java.sql.Date.valueOf(call.getDate()));
            ps.setTime(4, java.sql.Time.valueOf(call.getStart_time()));
            ps.setInt(5, call.getDuration_min());
            ps.setString(6, call.getTime_of_day());
            ps.setBigDecimal(7, call.getPrice());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    call.setId_call(keys.getInt(1));
                }
            }
        }
        return call;
    }

    // READ (один по id)
    public Call findById(int id) throws SQLException {
        String sql = "SELECT * FROM Звонок WHERE id_звонка = ?";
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
    public List<Call> findAll() throws SQLException {
        List<Call> calls = new ArrayList<>();
        String sql = "SELECT * FROM Звонок";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                calls.add(mapRow(rs));
            }
        }
        return calls;
    }

    // UPDATE
    public void update(Call call) throws SQLException {
        String sql = "UPDATE Звонок SET id_абонента_звонящего = ?, id_абонента_принимающего = ?, " +
                "дата = ?, время_начала = ?, длительность_мин = ?, время_суток = ?, стоимость = ? " +
                "WHERE id_звонка = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, call.getId_abonent_calling());
            ps.setInt(2, call.getId_abonent_accepting());
            ps.setDate(3, java.sql.Date.valueOf(call.getDate()));
            ps.setTime(4, java.sql.Time.valueOf(call.getStart_time()));
            ps.setInt(5, call.getDuration_min());
            ps.setString(6, call.getTime_of_day());
            ps.setBigDecimal(7, call.getPrice());
            ps.setInt(8, call.getId_call());
            ps.executeUpdate();
        }
    }

    // DELETE
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM Звонок WHERE id_звонка = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Вспомогательный метод: строка ResultSet -> объект Call
    private Call mapRow(ResultSet rs) throws SQLException {
        Call call = new Call();
        call.setId_call(rs.getInt("id_звонка"));
        call.setId_abonent_calling(rs.getInt("id_абонента_звонящего"));
        call.setId_abonent_accepting(rs.getInt("id_абонента_принимающего"));
        call.setDate(rs.getDate("дата").toLocalDate());
        call.setStart_time(rs.getTime("время_начала").toLocalTime());
        call.setDuration_min(rs.getInt("длительность_мин"));
        call.setTime_of_day(rs.getString("время_суток"));
        call.setPrice(rs.getBigDecimal("стоимость"));
        return call;
    }
}