package main.java.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import main.java.model.Seller;
import main.java.util.PasswordUtil;

public class SellerDAO {
    private static final String KOLOM =
            "id, nama_toko, alamat_toko, no_hp_toko, username, password";

    static Seller map(ResultSet rs) throws SQLException {
        return new Seller(rs.getInt("id"), rs.getString("nama_toko"),
                rs.getString("alamat_toko"), rs.getString("no_hp_toko"),
                rs.getString("username"), rs.getString("password"));
    }

    // ---------- READ ----------
    public List<Seller> getAll() throws SQLException {
        List<Seller> list = new ArrayList<>();
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT " + KOLOM + " FROM sopi_seller ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Seller getById(int id) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT " + KOLOM + " FROM sopi_seller WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    // ---------- CREATE ----------
    /** Password pada objek Seller harus sudah berupa hash (PasswordUtil.hash). */
    public void insert(Seller s) throws SQLException {
        String sql = "INSERT INTO sopi_seller (nama_toko, alamat_toko, no_hp_toko, username, password) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getNamaToko());
            ps.setString(2, s.getAlamatToko());
            ps.setString(3, s.getNoHPToko());
            ps.setString(4, s.getUsername());
            ps.setString(5, s.getPassword());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) s.setId(keys.getInt(1));
            }
        }
    }

    // ---------- UPDATE ----------
    public boolean update(Seller s) throws SQLException {
        String sql = "UPDATE sopi_seller SET nama_toko = ?, alamat_toko = ?, no_hp_toko = ?, "
                + "username = ?, password = ? WHERE id = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getNamaToko());
            ps.setString(2, s.getAlamatToko());
            ps.setString(3, s.getNoHPToko());
            ps.setString(4, s.getUsername());
            ps.setString(5, s.getPassword());
            ps.setInt(6, s.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // ---------- DELETE ----------
    public boolean delete(int id) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM sopi_seller WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ---------- LOGIN ----------
    /** Mengembalikan Seller jika username dan password cocok, selain itu null. */
    public Seller login(String username, String password) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM sopi_seller WHERE username = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;

                int id = rs.getInt("id");
                String namaToko = rs.getString("nama_toko");
                String alamatToko = rs.getString("alamat_toko");
                String noHPToko = rs.getString("no_hp_toko");
                String user = rs.getString("username");
                String stored = rs.getString("password");

                boolean ok;
                if (PasswordUtil.isHashed(stored)) {
                    ok = PasswordUtil.verify(password, stored);
                } else {
                    // Password lama masih plain text: cocokkan, lalu langsung upgrade ke hash.
                    ok = stored != null && stored.equals(password);
                    if (ok) stored = upgradeHash(conn, id, password);
                }
                if (!ok) return null;
                return new Seller(id, namaToko, alamatToko, noHPToko, user, stored);
            }
        }
    }

    private String upgradeHash(Connection conn, int id, String password) throws SQLException {
        String hash = PasswordUtil.hash(password);
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE sopi_seller SET password = ? WHERE id = ?")) {
            ps.setString(1, hash);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
        return hash;
    }
}
