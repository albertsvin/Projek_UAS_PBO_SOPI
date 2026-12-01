package main.java.controller;

import java.sql.SQLException;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import main.java.database.BuyerDAO;
import main.java.model.Buyer;

public class BuyerController implements Refreshable {
    private static final String HURUF = "[a-zA-ZÀ-ÿ ]+";

    @FXML private TextField namaField;
    @FXML private TextField kotaField;
    @FXML private TextField jalanField;
    @FXML private TextField kecamatanField;
    @FXML private TextField rtField;
    @FXML private TextField rwField;
    @FXML private TextField kodePosField;
    @FXML private TextField noHPField;

    @FXML private TableView<Buyer> buyerTable;
    @FXML private TableColumn<Buyer, String> namaColumn;
    @FXML private TableColumn<Buyer, String> alamatColumn;
    @FXML private TableColumn<Buyer, String> noHPColumn;

    private final BuyerDAO dao = new BuyerDAO();
    private final ObservableList<Buyer> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        namaColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNama()));
        alamatColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAlamat()));
        noHPColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNoHP()));
        buyerTable.setItems(data);

        buyerTable.getSelectionModel().selectedItemProperty().addListener((obs, old, b) -> {
            if (b == null) return;
            namaField.setText(b.getNama());
            kotaField.setText(b.getKota());
            jalanField.setText(b.getJalan());
            kecamatanField.setText(b.getKecamatan());
            rtField.setText(b.getRt());
            rwField.setText(b.getRw());
            kodePosField.setText(b.getKodePos());
            noHPField.setText(b.getNoHP());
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
        Buyer b = bacaForm(0);
        if (b == null) return;
        try {
            dao.insert(b);
            data.add(b);
            clearForm();
        } catch (SQLException e) {
            e.printStackTrace();
            Dialogs.error("Database Error", "Gagal menyimpan buyer: " + e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        Buyer selected = buyerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.warning("Pilih satu baris di tabel yang ingin diubah.");
            return;
        }
        Buyer updated = bacaForm(selected.getId());
        if (updated == null) return;
        if (!Dialogs.confirm("Yakin ingin mengubah data buyer ini?")) return;
        try {
            if (dao.update(updated)) {
                data.set(data.indexOf(selected), updated);
                clearForm();
            } else {
                Dialogs.error("Error", "Data tidak berhasil diubah.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            Dialogs.error("Database Error", "Gagal mengubah buyer: " + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        Buyer selected = buyerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.warning("Pilih satu baris di tabel yang ingin dihapus.");
            return;
        }
        if (!Dialogs.confirm("Yakin ingin menghapus buyer \"" + selected.getNama() + "\"?")) return;
        try {
            if (dao.delete(selected.getId())) {
                data.remove(selected);
                clearForm();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            Dialogs.error("Tidak bisa dihapus",
                    "Buyer ini sudah punya pesanan, hapus dulu pesanannya.\n\n" + e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        buyerTable.getSelectionModel().clearSelection();
        clearForm();
    }

    private void clearForm() {
        namaField.clear();
        kotaField.clear();
        jalanField.clear();
        kecamatanField.clear();
        rtField.clear();
        rwField.clear();
        kodePosField.clear();
        noHPField.clear();
    }

    /** Membaca & memvalidasi form (aturan sama seperti project lama). Null jika tidak valid. */
    private Buyer bacaForm(int id) {
        String nama = namaField.getText().trim();
        String kota = kotaField.getText().trim();
        String jalan = jalanField.getText().trim();
        String kecamatan = kecamatanField.getText().trim();
        String rt = rtField.getText().trim();
        String rw = rwField.getText().trim();
        String kodePos = kodePosField.getText().trim();
        String noHP = noHPField.getText().trim();

        if (!nama.matches(HURUF)) return gagal("Nama hanya boleh berisi huruf dan spasi.");
        if (!kota.matches(HURUF)) return gagal("Kota hanya boleh berisi huruf dan spasi.");
        if (!jalan.matches("[a-zA-ZÀ-ÿ0-9 .,/\\-]+"))
            return gagal("Jalan boleh berisi huruf, angka, spasi, titik, koma, garis miring, atau tanda -.");
        if (!kecamatan.matches(HURUF)) return gagal("Kecamatan hanya boleh berisi huruf dan spasi.");
        if (!rt.matches("\\d{1,5}")) return gagal("RT hanya boleh berupa angka.");
        if (!rw.matches("\\d{1,5}")) return gagal("RW hanya boleh berupa angka.");
        if (!kodePos.matches("\\d{5}")) return gagal("Kode pos harus terdiri dari tepat 5 angka.");
        if (!noHP.matches("\\d{1,20}")) return gagal("Nomor HP hanya boleh berisi angka.");

        return new Buyer(id, nama, kota, jalan, kecamatan, rt, rw, kodePos, noHP);
    }

    private Buyer gagal(String pesan) {
        Dialogs.warning(pesan);
        return null;
    }
}
