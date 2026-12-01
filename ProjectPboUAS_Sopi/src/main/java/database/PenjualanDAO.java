package main.java.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import main.java.model.Buyer;
import main.java.model.MetodePembayaran;
import main.java.model.Penjualan;
import main.java.model.Produk;
import main.java.model.Seller;

public class PenjualanDAO {

    public static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    // ---------- READ ----------
    public List<Penjualan> getAll() throws SQLException {
        Map<Integer, Buyer> buyers = new HashMap<>();
        for (Buyer b : new BuyerDAO().getAll()) buyers.put(b.getId(), b);

        Map<Integer, Seller> sellers = new HashMap<>();
        for (Seller s : new SellerDAO().getAll()) sellers.put(s.getId(), s);

        Map<Integer, MetodePembayaran> metodes = new HashMap<>();
        for (MetodePembayaran m : new MetodeDAO().getAll()) metodes.put(m.getId(), m);

        Map<Integer, List<Produk>> produkMap = new ProdukDAO().getAllPerPenjualan();

        List<Penjualan> list = new ArrayList<>();
        String sql = "SELECT id, no_pesanan, tanggal, buyer_id, seller_id, metode_id "
                + "FROM sopi_penjualan ORDER BY id DESC";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Penjualan p = new Penjualan(
                        sellers.get(rs.getInt("seller_id")),
                        metodes.get(rs.getInt("metode_id")));

                p.setId(rs.getInt("id"));
                p.setNoPesanan(rs.getString("no_pesanan"));

                Timestamp ts = rs.getTimestamp("tanggal");
                p.setTanggal(ts == null ? "" : ts.toLocalDateTime().format(FORMAT));

                p.setPembeli(buyers.get(rs.getInt("buyer_id")));

                List<Produk> items = produkMap.get(p.getId());
                if (items != null) p.getListProduk().addAll(items);

                list.add(p);
            }
        }
        return list;
    }

    // ---------- CREATE ----------
    /** Menyimpan pesanan + semua produknya dalam satu transaksi, dan mengurangi stok katalog. */
    public void insert(Penjualan p) throws SQLException {
        ProdukDAO produkDAO = new ProdukDAO();

        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // 1. Kurangi stok katalog (gagal dan rollback jika stok tidak cukup)
                Map<Integer, Integer> perKatalog = new HashMap<>();
                for (Produk produk : p.getListProduk()) {
                    perKatalog.merge(produk.getKatalogId(), produk.getKuantitas(), Integer::sum);
                }
                for (Map.Entry<Integer, Integer> e : perKatalog.entrySet()) {
                    if (!ProdukKatalogDAO.kurangiStok(conn, e.getKey(), e.getValue())) {
                        throw new SQLException("Stok produk (ID " + e.getKey()
                                + ") tidak cukup untuk jumlah " + e.getValue() + ".");
                    }
                }

                // 2. Simpan penjualan
                int id;
                String sql = "INSERT INTO sopi_penjualan "
                        + "(no_pesanan, tanggal, buyer_id, seller_id, metode_id) "
                        + "VALUES (?, ?, ?, ?, ?)";

                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, "TMP-" + System.nanoTime());
                    ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.parse(p.getTanggal(), FORMAT)));
                    ps.setInt(3, p.getPembeli().getId());
                    ps.setInt(4, p.getPenjual().getId());
                    ps.setInt(5, p.getMetode().getId());
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("Gagal mendapatkan ID penjualan.");
                        id = keys.getInt(1);
                    }
                }

                // 3. Nomor pesanan resmi
                String noPesanan = "ORD-" + id;
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE sopi_penjualan SET no_pesanan = ? WHERE id = ?")) {
                    ps.setString(1, noPesanan);
                    ps.setInt(2, id);
                    ps.executeUpdate();
                }

                // 4. Simpan tiap produk (sopi_produk + tabel subclass-nya)
                for (Produk produk : p.getListProduk()) {
                    produkDAO.insert(conn, id, produk);
                }

                conn.commit();
                p.setId(id);
                p.setNoPesanan(noPesanan);

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // ---------- DELETE ----------
    /** Menghapus pesanan (produknya ikut terhapus lewat ON DELETE CASCADE) dan mengembalikan stok. */
    public boolean delete(int id) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                Map<Integer, Integer> perKatalog = new HashMap<>();
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT katalog_id, SUM(kuantitas) AS qty FROM sopi_produk "
                        + "WHERE penjualan_id = ? GROUP BY katalog_id")) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) perKatalog.put(rs.getInt("katalog_id"), rs.getInt("qty"));
                    }
                }
                for (Map.Entry<Integer, Integer> e : perKatalog.entrySet()) {
                    ProdukKatalogDAO.tambahStok(conn, e.getKey(), e.getValue());
                }

                boolean deleted;
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM sopi_penjualan WHERE id = ?")) {
                    ps.setInt(1, id);
                    deleted = ps.executeUpdate() > 0;
                }

                conn.commit();
                return deleted;

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
