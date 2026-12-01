package main.java.controller;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import main.java.database.ProdukDAO;
import main.java.model.Produk;

/** Controller untuk class Produk: daftar item yang sudah terjual di semua pesanan. */
public class ProdukController implements Refreshable {
    @FXML private TableView<Produk> produkTable;
    @FXML private TableColumn<Produk, String> noPesananColumn;
    @FXML private TableColumn<Produk, String> namaColumn;
    @FXML private TableColumn<Produk, String> jenisColumn;
    @FXML private TableColumn<Produk, String> variasiColumn;
    @FXML private TableColumn<Produk, String> hargaColumn;
    @FXML private TableColumn<Produk, String> qtyColumn;
    @FXML private TableColumn<Produk, String> subtotalColumn;

    @FXML private Label totalItemLabel;
    @FXML private Label totalQtyLabel;
    @FXML private Label totalNilaiLabel;

    private final ProdukDAO dao = new ProdukDAO();
    private final ObservableList<Produk> data = FXCollections.observableArrayList();
    private Map<Integer, String> noPesananMap = new HashMap<>();

    @FXML
    public void initialize() {
        noPesananColumn.setCellValueFactory(c -> new SimpleStringProperty(
                noPesananMap.getOrDefault(c.getValue().getId(), "-")));
        // No. Pesanan hanya ditampilkan di baris pertama tiap pesanan; baris berikutnya
        // dengan nomor yang sama dikosongkan supaya tabel lebih rapi.
        noPesananColumn.setCellFactory(col -> new TableCell<Produk, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    return;
                }
                int i = getIndex();
                boolean sama = false;
                if (i > 0 && i - 1 < getTableView().getItems().size()) {
                    Produk sebelumnya = getTableView().getItems().get(i - 1);
                    sama = item.equals(noPesananMap.get(sebelumnya.getId()));
                }
                setText(sama ? null : item);
            }
        });
        namaColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getNamaProduk()));
        jenisColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getKatalog().getJenis()));
        variasiColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getVariasi()));
        hargaColumn.setCellValueFactory(c ->
                new SimpleStringProperty(rupiah(c.getValue().getHarga())));
        qtyColumn.setCellValueFactory(c ->
                new SimpleStringProperty(String.valueOf(c.getValue().getKuantitas())));
        subtotalColumn.setCellValueFactory(c ->
                new SimpleStringProperty(rupiah(c.getValue().hitungSubtotal())));
        produkTable.setItems(data);
        // Urutan baris berubah saat tabel di-sort, jadi gambar ulang agar No. Pesanan ikut menyesuaikan
        produkTable.setOnSort(e -> Platform.runLater(produkTable::refresh));
        refresh();
    }

    @Override
    public void refresh() {
        try {
            noPesananMap = dao.getNoPesananMap(); // harus diisi sebelum data, dipakai kolom No. Pesanan
            data.setAll(dao.getAll());
            hitungRekap();
            produkTable.refresh();
        } catch (SQLException e) {
            e.printStackTrace();
            Dialogs.error("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        refresh();
    }

    private void hitungRekap() {
        int qty = 0;
        float nilai = 0;
        for (Produk p : data) {
            qty += p.getKuantitas();
            nilai += p.hitungSubtotal();
        }
        totalItemLabel.setText(String.valueOf(data.size()));
        totalQtyLabel.setText(String.valueOf(qty));
        totalNilaiLabel.setText(rupiah(nilai));
    }

    private static String rupiah(float v) {
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        nf.setMaximumFractionDigits(0);
        return "Rp" + nf.format(Math.round(v));
    }
}
