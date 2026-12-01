package main.java.database;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import main.java.model.MetodePembayaran;

public class MetodeDAO {

    private static MetodePembayaran map(ResultSet rs) throws SQLException {
        return new MetodePembayaran(rs.getInt("id"), rs.getString("jenis"),
                rs.getFloat("biaya_layanan"));
    }

    public List<MetodePembayaran> getAll() throws SQLException {
        List<MetodePembayaran> list = new ArrayList<>();
        String sql = "SELECT id, jenis, biaya_layanan FROM sopi_metode ORDER BY id";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public MetodePembayaran getById(int id) throws SQLException {
        String sql = "SELECT id, jenis, biaya_layanan FROM sopi_metode WHERE id = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void insert(MetodePembayaran m) throws SQLException {
        String sql = "INSERT INTO sopi_metode (jenis, biaya_layanan) VALUES (?, ?)";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getJenisPembayaran());
            ps.setBigDecimal(2, BigDecimal.valueOf(Math.round(m.getBiayaLayanan())));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) m.setId(keys.getInt(1));
            }
        }
    }

    public boolean update(MetodePembayaran m) throws SQLException {
        String sql = "UPDATE sopi_metode SET jenis = ?, biaya_layanan = ? WHERE id = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getJenisPembayaran());
            ps.setBigDecimal(2, BigDecimal.valueOf(Math.round(m.getBiayaLayanan())));
            ps.setInt(3, m.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM sopi_metode WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
