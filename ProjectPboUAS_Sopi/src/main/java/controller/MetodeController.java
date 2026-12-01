package main.java.controller;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import main.java.database.MetodeDAO;
import main.java.model.MetodePembayaran;

/** Controller untuk class MetodePembayaran. */
public class MetodeController implements Refreshable {
    @FXML private TextField jenisField;
    @FXML private TextField biayaField;

    @FXML private TableView<MetodePembayaran> metodeTable;
    @FXML private TableColumn<MetodePembayaran, String> jenisColumn;
    @FXML private TableColumn<MetodePembayaran, String> biayaColumn;

    private final MetodeDAO dao = new MetodeDAO();
    private final ObservableList<MetodePembayaran> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        jenisColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getJenisPembayaran()));
        biayaColumn.setCellValueFactory(c ->
                new SimpleStringProperty(rupiah(c.getValue().getBiayaLayanan())));
        metodeTable.setItems(data);

        metodeTable.getSelectionModel().selectedItemProperty().addListener((obs, old, m) -> {
            if (m == null) return;
            jenisField.setText(m.getJenisPembayaran());
            biayaField.setText(String.valueOf(Math.round(m.getBiayaLayanan())));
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
    private void handleSubmit() {
        MetodePembayaran m = bacaForm(0);
        if (m == null) return;
        try {
            dao.insert(m);
            data.add(m);
            clearForm();
        } catch (SQLException e) {
            e.printStackTrace();
            Dialogs.error("Database Error", "Gagal menyimpan metode pembayaran: " + e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        MetodePembayaran selected = metodeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.warning("Pilih satu baris di tabel yang ingin diubah.");
            return;
        }
        MetodePembayaran updated = bacaForm(selected.getId());
        if (updated == null) return;
        if (!Dialogs.confirm("Yakin ingin mengubah metode pembayaran ini?")) return;
        try {
            if (dao.update(updated)) {
                data.set(data.indexOf(selected), updated);
                clearForm();
            } else {
                Dialogs.error("Error", "Data tidak berhasil diubah.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            Dialogs.error("Database Error", "Gagal mengubah metode pembayaran: " + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        MetodePembayaran selected = metodeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.warning("Pilih satu baris di tabel yang ingin dihapus.");
            return;
        }
        if (!Dialogs.confirm("Yakin ingin menghapus metode \"" + selected.getJenisPembayaran() + "\"?")) return;
        try {
            if (dao.delete(selected.getId())) {
                data.remove(selected);
                clearForm();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            Dialogs.error("Tidak bisa dihapus",
                    "Metode ini sudah dipakai di pesanan, hapus dulu pesanannya.\n\n" + e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        metodeTable.getSelectionModel().clearSelection();
        clearForm();
    }

    private void clearForm() {
        jenisField.clear();
        biayaField.clear();
    }

    /** Membaca dan memvalidasi form. Null jika tidak valid. */
    private MetodePembayaran bacaForm(int id) {
        String jenis = jenisField.getText().trim();
        String biaya = biayaField.getText().trim();

        if (jenis.isEmpty() || jenis.length() > 30) {
            Dialogs.warning("Jenis pembayaran wajib diisi (maksimal 30 karakter).");
            return null;
        }
        if (!biaya.matches("\\d{1,9}")) {
            Dialogs.warning("Biaya layanan hanya boleh berisi angka (isi 0 jika gratis).");
            return null;
        }
        return new MetodePembayaran(id, jenis, Float.parseFloat(biaya));
    }

    private static String rupiah(float v) {
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        nf.setMaximumFractionDigits(0);
        return "Rp" + nf.format(Math.round(v));
    }
}
