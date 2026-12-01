package main.java.controller;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import main.java.database.ProdukKatalogDAO;
import main.java.model.ProdukKatalog;

public class ProdukKatalogController implements Refreshable {
    @FXML private TableView<ProdukKatalog> produkTable;
    @FXML private TableColumn<ProdukKatalog, String> namaColumn;
    @FXML private TableColumn<ProdukKatalog, String> jenisColumn;
    @FXML private TableColumn<ProdukKatalog, String> hargaColumn;
    @FXML private TableColumn<ProdukKatalog, String> stokColumn;
    @FXML private Label namaLabel;
    @FXML private TextField hargaField;
    @FXML private TextField stokField;

    private final ProdukKatalogDAO dao = new ProdukKatalogDAO();
    private final ObservableList<ProdukKatalog> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        namaColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNama()));
        jenisColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJenis()));
        hargaColumn.setCellValueFactory(c -> new SimpleStringProperty(rupiah(c.getValue().getHarga())));
        stokColumn.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getStok())));
        produkTable.setItems(data);

        produkTable.getSelectionModel().selectedItemProperty().addListener((obs, old, k) -> {
            if (k == null) {
                namaLabel.setText("(pilih produk di tabel)");
                hargaField.clear();
            } else {
                namaLabel.setText(k.getNama());
                hargaField.setText(String.valueOf(Math.round(k.getHarga())));
            }
        });
        refresh();
    }

    @Override
    public void refresh() {
        try {
            data.setAll(dao.getAll());
        } catch (SQLException e) {
            e.printStackTrace();
            Dialogs.error("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleUbahHarga() {
        ProdukKatalog selected = produkTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.warning("Pilih produk di tabel dulu.");
            return;
        }
        float harga;
        try {
            harga = Float.parseFloat(hargaField.getText().trim());
        } catch (NumberFormatException e) {
            Dialogs.warning("Harga harus berupa angka.");
            return;
        }
        if (harga <= 0) {
            Dialogs.warning("Harga harus lebih dari 0.");
            return;
        }
        try {
            if (dao.updateHarga(selected.getId(), harga)) {
                refresh();
                Dialogs.info("Berhasil", "Harga diubah. Pesanan lama tetap memakai harga saat dibeli.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            Dialogs.error("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleTambahStok() {
        ubahStok(1);
    }

    @FXML
    private void handleKurangiStok() {
        ubahStok(-1);
    }

    private void ubahStok(int arah) {
        ProdukKatalog selected = produkTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.warning("Pilih produk di tabel dulu.");
            return;
        }
        int jumlah;
        try {
            jumlah = Integer.parseInt(stokField.getText().trim());
        } catch (NumberFormatException e) {
            Dialogs.warning("Jumlah stok harus berupa bilangan bulat.");
            return;
        }
        if (jumlah <= 0) {
            Dialogs.warning("Jumlah stok harus lebih dari 0.");
            return;
        }
        if (arah < 0 && jumlah > selected.getStok()) {
            Dialogs.warning("Stok tidak cukup. Stok saat ini: " + selected.getStok() + ".");
            return;
        }
        try {
            if (dao.ubahStok(selected.getId(), arah * jumlah)) {
                int id = selected.getId();
                refresh();
                data.stream().filter(k -> k.getId() == id).findFirst()
                        .ifPresent(k -> produkTable.getSelectionModel().select(k));
                stokField.clear();
            } else {
                Dialogs.warning("Stok gagal diubah (stok tidak cukup).");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            Dialogs.error("Database Error", e.getMessage());
        }
    }

    private static String rupiah(float v) {
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        nf.setMaximumFractionDigits(0);
        return "Rp" + nf.format(Math.round(v));
    }
}
