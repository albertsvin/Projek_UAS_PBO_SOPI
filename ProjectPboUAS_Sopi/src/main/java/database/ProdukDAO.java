package main.java.database;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import main.java.model.Kacamata;
import main.java.model.KaosKaki;
import main.java.model.Pakaian;
import main.java.model.Produk;
import main.java.model.ProdukKatalog;
import main.java.model.Sepatu;
import main.java.model.Topi;

/** DAO untuk Produk (item yang dibeli) + tabel subclass-nya (pakaian, sepatu, kacamata, kaoskaki, topi). */
public class ProdukDAO {

    private static final String SELECT_SEMUA =
            "SELECT p.id, p.penjualan_id, p.katalog_id, p.harga, p.kuantitas, "
          + "pk.jenis_pakaian, pk.ukuran AS ukuran_pakaian, "
          + "sp.ukuran_sepatu, "
          + "kc.warna AS warna_kacamata, kc.tipe_lensa, "
          + "kk.warna AS warna_kaoskaki, kk.ukuran AS ukuran_kaoskaki, "
          + "tp.warna AS warna_topi, tp.jenis_topi "
          + "FROM sopi_produk p "
          + "LEFT JOIN sopi_pakaian pk ON pk.id = p.id "
          + "LEFT JOIN sopi_sepatu sp ON sp.id = p.id "
          + "LEFT JOIN sopi_kacamata kc ON kc.id = p.id "
          + "LEFT JOIN sopi_kaoskaki kk ON kk.id = p.id "
          + "LEFT JOIN sopi_topi tp ON tp.id = p.id "
          + "ORDER BY p.penjualan_id, p.id";

    private static final class Row {
        final int penjualanId;
        final Produk produk;

        Row(int penjualanId, Produk produk) {
            this.penjualanId = penjualanId;
            this.produk = produk;
        }
    }

    // ---------- READ ----------

    /** Semua item yang pernah terjual. */
    public List<Produk> getAll() throws SQLException {
        List<Produk> list = new ArrayList<>();
        for (Row r : bacaSemua()) list.add(r.produk);
        return list;
    }

    /** Semua item, dikelompokkan berdasarkan id penjualannya. */
    public Map<Integer, List<Produk>> getAllPerPenjualan() throws SQLException {
        Map<Integer, List<Produk>> hasil = new HashMap<>();
        for (Row r : bacaSemua()) {
            hasil.computeIfAbsent(r.penjualanId, key -> new ArrayList<>()).add(r.produk);
        }
        return hasil;
    }

    /** id produk -> nomor pesanan tempat produk itu dibeli. */
    public Map<Integer, String> getNoPesananMap() throws SQLException {
        Map<Integer, String> map = new HashMap<>();
        String sql = "SELECT p.id, j.no_pesanan FROM sopi_produk p "
                + "JOIN sopi_penjualan j ON j.id = p.penjualan_id";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) map.put(rs.getInt("id"), rs.getString("no_pesanan"));
        }
        return map;
    }

    private List<Row> bacaSemua() throws SQLException {
        Map<Integer, ProdukKatalog> katalog = new HashMap<>();
        for (ProdukKatalog k : new ProdukKatalogDAO().getAll()) katalog.put(k.getId(), k);

        List<Row> hasil = new ArrayList<>();
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_SEMUA);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(baca(rs, katalog));
        }
        return hasil;
    }

    private Row baca(ResultSet rs, Map<Integer, ProdukKatalog> katalog) throws SQLException {
        ProdukKatalog k = katalog.get(rs.getInt("katalog_id"));
        if (k == null) {
            throw new SQLException("Katalog produk tidak ditemukan untuk produk ID " + rs.getInt("id"));
        }

        String v1;
        String v2 = null;
        switch (k.getJenis()) {
            case ProdukKatalog.PAKAIAN:
                v1 = rs.getString("jenis_pakaian");
                v2 = rs.getString("ukuran_pakaian");
                break;
            case ProdukKatalog.SEPATU:
                v1 = String.valueOf(rs.getInt("ukuran_sepatu"));
                break;
            case ProdukKatalog.KACAMATA:
                v1 = rs.getString("warna_kacamata");
                v2 = rs.getString("tipe_lensa");
                break;
            case ProdukKatalog.KAOSKAKI:
                v1 = rs.getString("warna_kaoskaki");
                v2 = rs.getString("ukuran_kaoskaki");
                break;
            case ProdukKatalog.TOPI:
                v1 = rs.getString("warna_topi");
                v2 = rs.getString("jenis_topi");
                break;
            default:
                throw new SQLException("Jenis produk tidak dikenal: " + k.getJenis());
        }

        Produk p = Produk.buat(k, rs.getFloat("harga"), rs.getInt("kuantitas"), v1, v2);
        p.setId(rs.getInt("id"));
        return new Row(rs.getInt("penjualan_id"), p);
    }

    // ---------- CREATE ----------

    /** Menyimpan satu produk ke sopi_produk + tabel subclass-nya. Dipanggil dari PenjualanDAO (satu transaksi). */
    void insert(Connection conn, int penjualanId, Produk p) throws SQLException {
        String sql = "INSERT INTO sopi_produk (penjualan_id, katalog_id, harga, kuantitas) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, penjualanId);
            ps.setInt(2, p.getKatalogId());
            ps.setBigDecimal(3, BigDecimal.valueOf(Math.round(p.getHarga())));
            ps.setInt(4, p.getKuantitas());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Gagal mendapatkan ID produk.");
                p.setId(keys.getInt(1));
            }
        }
        insertDetail(conn, p);
    }

    private void insertDetail(Connection conn, Produk p) throws SQLException {
        String sql;
        if (p instanceof Pakaian) {
            sql = "INSERT INTO sopi_pakaian (id, jenis_pakaian, ukuran) VALUES (?, ?, ?)";
        } else if (p instanceof Sepatu) {
            sql = "INSERT INTO sopi_sepatu (id, ukuran_sepatu) VALUES (?, ?)";
        } else if (p instanceof Kacamata) {
            sql = "INSERT INTO sopi_kacamata (id, warna, tipe_lensa) VALUES (?, ?, ?)";
        } else if (p instanceof KaosKaki) {
            sql = "INSERT INTO sopi_kaoskaki (id, warna, ukuran) VALUES (?, ?, ?)";
        } else if (p instanceof Topi) {
            sql = "INSERT INTO sopi_topi (id, warna, jenis_topi) VALUES (?, ?, ?)";
        } else {
            throw new SQLException("Jenis produk tidak dikenal: " + p.getClass().getSimpleName());
        }

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            if (p instanceof Sepatu) {
                ps.setInt(2, ((Sepatu) p).getUkuranSepatu());
            } else {
                ps.setString(2, p.getVarian1());
                ps.setString(3, p.getVarian2());
            }
            ps.executeUpdate();
        }
    }
}
