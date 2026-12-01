package main.java.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import main.java.model.Buyer;

public class BuyerDAO {
    static Buyer map(ResultSet rs) throws SQLException {
        return new Buyer(rs.getInt("id"), rs.getString("nama"), rs.getString("kota"),
                rs.getString("jalan"), rs.getString("kecamatan"), rs.getString("rt"),
                rs.getString("rw"), rs.getString("kode_pos").trim(), rs.getString("no_hp"));
    }

    public List<Buyer> getAll() throws SQLException {
        String sql = "SELECT id, nama, kota, jalan, kecamatan, rt, rw, kode_pos, no_hp "
                + "FROM sopi_buyer ORDER BY id";
        List<Buyer> list = new ArrayList<>();
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public void insert(Buyer b) throws SQLException {
        String sql = "INSERT INTO sopi_buyer (nama, kota, jalan, kecamatan, rt, rw, kode_pos, no_hp) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, b);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) b.setId(keys.getInt(1));
            }
        }
    }

    public boolean update(Buyer b) throws SQLException {
        String sql = "UPDATE sopi_buyer SET nama=?, kota=?, jalan=?, kecamatan=?, rt=?, rw=?, "
                + "kode_pos=?, no_hp=? WHERE id=?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, b);
            ps.setInt(9, b.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM sopi_buyer WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private void bind(PreparedStatement ps, Buyer b) throws SQLException {
        ps.setString(1, b.getNama());
        ps.setString(2, b.getKota());
        ps.setString(3, b.getJalan());
        ps.setString(4, b.getKecamatan());
        ps.setString(5, b.getRt());
        ps.setString(6, b.getRw());
        ps.setString(7, b.getKodePos());
        ps.setString(8, b.getNoHP());
    }
}
