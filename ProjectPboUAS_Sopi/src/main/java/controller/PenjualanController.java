package main.java.controller;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Locale;
import java.util.StringJoiner;
import java.util.function.Supplier;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import main.java.database.BuyerDAO;
import main.java.database.MetodeDAO;
import main.java.database.PenjualanDAO;
import main.java.database.ProdukKatalogDAO;
import main.java.model.Buyer;
import main.java.model.MetodePembayaran;
import main.java.model.Pengiriman;
import main.java.model.Penjualan;
import main.java.model.Produk;
import main.java.model.ProdukKatalog;
import main.java.view.InvoiceView;
import main.java.view.Session;

/**
 * Controller untuk class Penjualan.
 * Tab "Buat Pesanan": pilih buyer, tambah produk ke keranjang, simpan, cetak invoice.
 * Tab "Riwayat Pesanan": daftar pesanan, cetak ulang invoice, hapus pesanan.
 */
public class PenjualanController implements Invoice, Refreshable {

    // ---------- Tab Buat Pesanan ----------
    @FXML private ComboBox<Buyer> buyerCombo;
    @FXML private Label sellerLabel;
    @FXML private ComboBox<MetodePembayaran> metodeCombo;
    @FXML private ComboBox<ProdukKatalog> produkCombo;
    @FXML private Label hargaLabel;
    @FXML private VBox variasiBox;
    @FXML private Spinner<Integer> qtySpinner;

    @FXML private TableView<Produk> cartTable;
    @FXML private TableColumn<Produk, String> cartNoColumn;
    @FXML private TableColumn<Produk, String> cartProdukColumn;
    @FXML private TableColumn<Produk, String> cartVariasiColumn;
    @FXML private TableColumn<Produk, String> cartHargaColumn;
    @FXML private TableColumn<Produk, String> cartQtyColumn;
    @FXML private TableColumn<Produk, String> cartSubtotalColumn;

    @FXML private Label subtotalLabel;
    @FXML private Label ongkirLabel;
    @FXML private Label layananLabel;
    @FXML private Label totalLabel;

    // ---------- Tab Riwayat Pesanan ----------
    @FXML private TableView<Penjualan> penjualanTable;
    @FXML private TableColumn<Penjualan, String> noPesananColumn;
    @FXML private TableColumn<Penjualan, String> tanggalColumn;
    @FXML private TableColumn<Penjualan, String> buyerColumn;
    @FXML private TableColumn<Penjualan, String> riwayatProdukColumn;
    @FXML private TableColumn<Penjualan, String> metodeColumn;
    @FXML private TableColumn<Penjualan, String> totalColumn;

    private final BuyerDAO buyerDAO = new BuyerDAO();
    private final MetodeDAO metodeDAO = new MetodeDAO();
    private final ProdukKatalogDAO produkKatalogDAO = new ProdukKatalogDAO();
    private final PenjualanDAO penjualanDAO = new PenjualanDAO();

    private final ObservableList<Buyer> buyers = FXCollections.observableArrayList();
    private final ObservableList<MetodePembayaran> metodeList = FXCollections.observableArrayList();
    private final ObservableList<ProdukKatalog> katalog = FXCollections.observableArrayList();
    private final ObservableList<Produk> cartItems = FXCollections.observableArrayList();
    private final ObservableList<Penjualan> riwayat = FXCollections.observableArrayList();

    private MetodePembayaran metode;
    private Penjualan draft;
    private Penjualan lastSaved;

    /** Mengembalikan {varian1, varian2} dari input variasi. */
    private Supplier<String[]> varianSupplier = () -> null;

    @FXML
    public void initialize() {
        buyerCombo.setItems(buyers);
        metodeCombo.setItems(metodeList);
        produkCombo.setItems(katalog);

        qtySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1));
        qtySpinner.setEditable(true);

        // Kolom keranjang
        cartNoColumn.setCellValueFactory(c -> new SimpleStringProperty(
                String.valueOf(cartItems.indexOf(c.getValue()) + 1)));
        cartProdukColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getNamaProduk()));
        cartVariasiColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getVariasi()));
        cartHargaColumn.setCellValueFactory(c ->
                new SimpleStringProperty(rupiah(c.getValue().getHarga())));
        cartQtyColumn.setCellValueFactory(c ->
                new SimpleStringProperty(String.valueOf(c.getValue().getKuantitas())));
        cartSubtotalColumn.setCellValueFactory(c ->
                new SimpleStringProperty(rupiah(c.getValue().hitungSubtotal())));
        cartTable.setItems(cartItems);

        // Kolom riwayat
        noPesananColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getNoPesanan()));
        tanggalColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getTanggal()));
        buyerColumn.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getPembeli() == null ? "-" : c.getValue().getPembeli().getNama()));
        riwayatProdukColumn.setCellValueFactory(c ->
                new SimpleStringProperty(formatProduk(c.getValue())));
        metodeColumn.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMetode() == null ? "-" : c.getValue().getMetode().getJenisPembayaran()));
        totalColumn.setCellValueFactory(c ->
                new SimpleStringProperty(rupiah(c.getValue().getTotalPembayaran())));
        penjualanTable.setItems(riwayat);

        produkCombo.getSelectionModel().selectedItemProperty().addListener((obs, old, k) -> {
            hargaLabel.setText(k == null ? "-" : rupiah(k.getHarga()));
            bangunVariasi(k);
        });

        // Menampilkan nama metode dan biaya layanan di ComboBox.
        metodeCombo.setCellFactory(listView -> new ListCell<MetodePembayaran>() {
            @Override
            protected void updateItem(MetodePembayaran item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getJenisPembayaran() + " (Biaya layanan "
                            + rupiah(item.getBiayaLayanan()) + ")");
                }
            }
        });

        metodeCombo.setButtonCell(new ListCell<MetodePembayaran>() {
            @Override
            protected void updateItem(MetodePembayaran item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Pilih metode pembayaran");
                } else {
                    setText(item.getJenisPembayaran() + " (" + rupiah(item.getBiayaLayanan()) + ")");
                }
            }
        });

        metodeCombo.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                metode = newValue;
                if (draft != null) {
                    draft.setMetode(metode);
                    segarkanKeranjang();
                }
            }
        });

        sellerLabel.setText(Session.getSeller() == null ? "-" : Session.getSeller().getNamaToko());

        refresh();
        resetDraft();
    }

    /** Memuat ulang buyer, katalog, metode pembayaran, dan riwayat dari database. */
    @Override
    public void refresh() {
        try {
            Buyer pilihBuyer = buyerCombo.getValue();
            ProdukKatalog pilihProduk = produkCombo.getValue();
            MetodePembayaran pilihMetode = metodeCombo.getValue();

            buyers.setAll(buyerDAO.getAll());
            katalog.setAll(produkKatalogDAO.getAll());
            metodeList.setAll(metodeDAO.getAll());
            riwayat.setAll(penjualanDAO.getAll());

            if (pilihBuyer != null) {
                for (Buyer b : buyers) {
                    if (b.getId() == pilihBuyer.getId()) buyerCombo.setValue(b);
                }
            }
            if (pilihProduk != null) {
                for (ProdukKatalog k : katalog) {
                    if (k.getId() == pilihProduk.getId()) produkCombo.setValue(k);
                }
            }
            pilihMetodeAwal(pilihMetode);

        } catch (SQLException e) {
            e.printStackTrace();
            Dialogs.error("Database Error", e.getMessage());
        }
    }

    /** Pertahankan pilihan sebelumnya; kalau tidak ada, SopiPay; kalau tidak ada juga, metode pertama. */
    private void pilihMetodeAwal(MetodePembayaran sebelumnya) {
        MetodePembayaran terpilih = null;

        if (sebelumnya != null) {
            for (MetodePembayaran m : metodeList) {
                if (m.getId() == sebelumnya.getId()) {
                    terpilih = m;
                    break;
                }
            }
        }
        if (terpilih == null) {
            for (MetodePembayaran m : metodeList) {
                if (m.getJenisPembayaran().equalsIgnoreCase("SopiPay")) {
                    terpilih = m;
                    break;
                }
            }
        }
        if (terpilih == null && !metodeList.isEmpty()) {
            terpilih = metodeList.get(0);
        }
        metodeCombo.setValue(terpilih);
    }

    // ---------- Variasi per jenis produk ----------

    private ComboBox<String> tambahCombo(String label, String... pilihan) {
        Label l = new Label(label);
        ComboBox<String> combo = new ComboBox<>(FXCollections.observableArrayList(pilihan));
        combo.setPromptText("Pilih " + label.toLowerCase());
        combo.setPrefWidth(260);
        variasiBox.getChildren().addAll(l, combo);
        return combo;
    }

    private void bangunVariasi(ProdukKatalog k) {
        variasiBox.getChildren().clear();
        varianSupplier = () -> null;

        if (k == null) return;

        switch (k.getJenis()) {

            case ProdukKatalog.PAKAIAN: {
                ComboBox<String> ukuran = tambahCombo("Ukuran baju", "S", "M", "L", "XL", "XXL");
                varianSupplier = () -> ukuran.getValue() == null
                        ? null
                        : new String[] {"Kaos", ukuran.getValue()};
                break;
            }

            case ProdukKatalog.SEPATU: {
                String[] ukuranSepatu = new String[11];
                for (int i = 0; i < 11; i++) {
                    ukuranSepatu[i] = String.valueOf(35 + i);
                }
                ComboBox<String> ukuran = tambahCombo("Ukuran sepatu", ukuranSepatu);
                varianSupplier = () -> ukuran.getValue() == null
                        ? null
                        : new String[] {ukuran.getValue(), null};
                break;
            }

            case ProdukKatalog.KACAMATA: {
                ComboBox<String> warna = tambahCombo("Warna",
                        "Hitam", "Putih", "Coklat", "Biru", "Transparan");
                ComboBox<String> lensa = tambahCombo("Tipe lensa",
                        "Minus", "Anti Radiasi", "Minus + Anti Radiasi");
                ComboBox<String> minus = tambahCombo("Minus berapa (1 - 6)",
                        "1", "2", "3", "4", "5", "6");

                minus.setDisable(true);

                lensa.valueProperty().addListener((obs, old, v) -> {
                    boolean pakaiMinus = v != null && v.contains("Minus");
                    minus.setDisable(!pakaiMinus);
                    if (!pakaiMinus) {
                        minus.setValue(null);
                    }
                });

                varianSupplier = () -> {
                    String l = lensa.getValue();

                    if (warna.getValue() == null || l == null) {
                        return null;
                    }
                    if (l.equals("Anti Radiasi")) {
                        return new String[] {warna.getValue(), "AR"};
                    }
                    if (minus.getValue() == null) {
                        return null;
                    }

                    String m = minus.getValue().equals("1") ? "M" : "M" + minus.getValue();

                    return new String[] {
                            warna.getValue(),
                            l.equals("Minus") ? m : m + "+AR"
                    };
                };
                break;
            }

            case ProdukKatalog.KAOSKAKI: {
                ComboBox<String> warna = tambahCombo("Warna",
                        "Hitam", "Putih", "Abu-abu", "Biru", "Merah");
                ComboBox<String> ukuran = tambahCombo("Ukuran",
                        "XS (17-18 cm)", "S (19-20 cm)", "M (21-22 cm)",
                        "L (23-24 cm)", "XL (25-26 cm)");

                varianSupplier = () -> warna.getValue() == null || ukuran.getValue() == null
                        ? null
                        : new String[] {warna.getValue(), ukuran.getValue()};
                break;
            }

            case ProdukKatalog.TOPI: {
                ComboBox<String> jenis = tambahCombo("Jenis topi",
                        "Baseball Cap", "Bucket Hat", "Trucker Hat", "Beanie Hat");
                ComboBox<String> warna = tambahCombo("Warna",
                        "Hitam", "Putih", "Coklat", "Biru", "Merah");

                varianSupplier = () -> jenis.getValue() == null || warna.getValue() == null
                        ? null
                        : new String[] {warna.getValue(), jenis.getValue()};
                break;
            }

            default:
                break;
        }
    }

    // ---------- Keranjang ----------

    @FXML
    private void handleTambah() {
        ProdukKatalog k = produkCombo.getValue();

        if (k == null) {
            Dialogs.warning("Pilih produk terlebih dahulu.");
            return;
        }

        String[] varian = varianSupplier.get();

        if (varian == null) {
            Dialogs.warning("Lengkapi variasi produk (ukuran / warna / dll) terlebih dahulu.");
            return;
        }

        qtySpinner.increment(0);

        Integer qty = qtySpinner.getValue();

        if (qty == null || qty <= 0) {
            Dialogs.warning("Kuantitas harus lebih dari 0.");
            return;
        }

        int sudahDiKeranjang = draft.getListProduk().stream()
                .filter(x -> x.getKatalogId() == k.getId())
                .mapToInt(Produk::getKuantitas).sum();

        if (sudahDiKeranjang + qty > k.getStok()) {
            Dialogs.warning("Stok " + k.getNama() + " tidak cukup. Sisa stok: "
                    + (k.getStok() - sudahDiKeranjang) + ".");
            return;
        }

        try {
            draft.addProduk(k.buatProduk(qty, varian[0], varian[1]));
        } catch (IllegalArgumentException e) {
            Dialogs.warning(e.getMessage());
            return;
        }

        segarkanKeranjang();

        produkCombo.setValue(null);
        qtySpinner.getValueFactory().setValue(1);
    }

    @FXML
    private void handleHapusItem() {
        Produk selected = cartTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            Dialogs.warning("Pilih item di keranjang yang ingin dihapus.");
            return;
        }

        draft.getListProduk().remove(selected);
        segarkanKeranjang();
    }

    @FXML
    private void handleKosongkan() {
        if (draft.getListProduk().isEmpty()) return;

        if (Dialogs.confirm("Kosongkan seluruh keranjang?")) {
            resetDraft();
        }
    }

    private void resetDraft() {
        draft = new Penjualan(Session.getSeller(), metode);
        segarkanKeranjang();
    }

    private void segarkanKeranjang() {
        cartItems.setAll(draft.getListProduk());

        subtotalLabel.setText(rupiah(draft.getSubtotal()));
        ongkirLabel.setText(rupiah(draft.getOngkir()));
        layananLabel.setText(rupiah(draft.getBiayaLayanan()));
        totalLabel.setText(rupiah(draft.getTotalPembayaran()));
    }

    // ---------- Simpan dan Invoice ----------

    @FXML
    private void handleSimpan() {
        if (buyerCombo.getValue() == null) {
            Dialogs.warning("Pilih buyer terlebih dahulu. Buyer baru bisa ditambah di menu Kelola Buyer.");
            return;
        }

        if (metodeCombo.getValue() == null) {
            Dialogs.warning("Pilih metode pembayaran terlebih dahulu.");
            return;
        }

        if (draft.getListProduk().isEmpty()) {
            Dialogs.warning("Keranjang masih kosong. Tambahkan setidaknya satu produk.");
            return;
        }

        draft.setPembeli(buyerCombo.getValue());
        draft.setMetode(metodeCombo.getValue());

        // Waktu transaksi real-time WIB.
        draft.setTanggal(LocalDateTime.now(ZoneId.of("Asia/Jakarta")).format(PenjualanDAO.FORMAT));

        try {
            penjualanDAO.insert(draft);
        } catch (SQLException e) {
            e.printStackTrace();
            Dialogs.error("Database Error", "Gagal menyimpan pesanan: " + e.getMessage());
            refresh();
            return;
        }

        draft.getListProduk().forEach(p -> {
            if (p instanceof Pengiriman) {
                ((Pengiriman) p).kirim();
            }
        });

        lastSaved = draft;

        resetDraft();
        buyerCombo.setValue(null);
        refresh(); // muat ulang stok terbaru dan riwayat

        handleInvoiceTerakhir();
    }

    /** Tombol "Invoice Terakhir" di tab Buat Pesanan. */
    @FXML
    private void handleInvoiceTerakhir() {
        if (lastSaved == null) {
            Dialogs.warning("Belum ada pesanan yang disimpan. Invoice lama bisa dicetak dari tab Riwayat Pesanan.");
            return;
        }

        InvoiceView.show(lastSaved);
    }

    // ---------- Riwayat ----------

    /** Interface Invoice: cetak invoice pesanan yang dipilih di tab Riwayat. */
    @Override
    @FXML
    public void generateInvoice() {
        Penjualan selected = penjualanTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            Dialogs.warning("Pilih pesanan di tabel yang ingin dicetak invoice-nya.");
            return;
        }

        if (selected.getPembeli() == null) {
            Dialogs.warning("Data buyer pesanan ini tidak ditemukan.");
            return;
        }

        InvoiceView.show(selected);
    }

    @FXML
    private void handleHapusPesanan() {
        Penjualan selected = penjualanTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            Dialogs.warning("Pilih pesanan di tabel yang ingin dihapus.");
            return;
        }

        if (!Dialogs.confirm("Yakin ingin menghapus pesanan " + selected.getNoPesanan() + "?")) {
            return;
        }

        try {
            if (penjualanDAO.delete(selected.getId())) {
                refresh(); // riwayat dan stok katalog dimuat ulang
            }
        } catch (SQLException e) {
            e.printStackTrace();
            Dialogs.error("Database Error", "Gagal menghapus pesanan: " + e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        refresh();
    }

    private String formatProduk(Penjualan penjualan) {
        StringJoiner sj = new StringJoiner(", ");
        for (Produk produk : penjualan.getListProduk()) {
            sj.add(produk.getNamaProduk() + " (" + produk.getVariasi() + ") x" + produk.getKuantitas());
        }
        return sj.toString();
    }

    private static String rupiah(float v) {
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        nf.setMaximumFractionDigits(0);
        return "Rp" + nf.format(Math.round(v));
    }
}
