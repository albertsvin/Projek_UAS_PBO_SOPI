package main.java.database;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import main.java.model.ProdukKatalog;

public class ProdukKatalogDAO {

    public List<ProdukKatalog> getAll() throws SQLException {
        String sql = "SELECT id, jenis, nama, harga, stok FROM sopi_produk_katalog ORDER BY id";
        List<ProdukKatalog> list = new ArrayList<>();
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new ProdukKatalog(rs.getInt("id"), rs.getString("jenis"),
                        rs.getString("nama"), rs.getFloat("harga"), rs.getInt("stok")));
            }
        }
        return list;
    }

    public boolean updateHarga(int id, float harga) throws SQLException {
        String sql = "UPDATE sopi_produk_katalog SET harga = ? WHERE id = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, BigDecimal.valueOf(Math.round(harga)));
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Menambah (jumlah positif) atau mengurangi (jumlah negatif) stok.
     * Mengembalikan false jika stok tidak cukup untuk dikurangi atau produk tidak ada.
     */
    public boolean ubahStok(int id, int jumlah) throws SQLException {
        String sql = "UPDATE sopi_produk_katalog SET stok = stok + ? WHERE id = ? AND stok + ? >= 0";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jumlah);
            ps.setInt(2, id);
            ps.setInt(3, jumlah);
            return ps.executeUpdate() > 0;
        }
    }

    /** Dipakai PenjualanDAO di dalam transaksi. False jika stok tidak cukup. */
    static boolean kurangiStok(Connection conn, int id, int jumlah) throws SQLException {
        String sql = "UPDATE sopi_produk_katalog SET stok = stok - ? WHERE id = ? AND stok >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jumlah);
            ps.setInt(2, id);
            ps.setInt(3, jumlah);
            return ps.executeUpdate() > 0;
        }
    }

    /** Dipakai PenjualanDAO saat pesanan dihapus (stok dikembalikan). */
    static void tambahStok(Connection conn, int id, int jumlah) throws SQLException {
        String sql = "UPDATE sopi_produk_katalog SET stok = stok + ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jumlah);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }
}
