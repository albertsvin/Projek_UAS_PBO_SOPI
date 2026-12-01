package main.java.controller;

import java.sql.SQLException;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import main.java.database.SellerDAO;
import main.java.model.Seller;
import main.java.util.PasswordUtil;
import main.java.view.Session;

/** Controller untuk class Seller: kelola akun seller (tambah, ubah, hapus). */
public class SellerController implements Refreshable {
    private static final int PASSWORD_MIN = 6;

    @FXML private TextField namaTokoField;
    @FXML private TextField noHPTokoField;
    @FXML private TextField alamatTokoField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    @FXML private TableView<Seller> sellerTable;
    @FXML private TableColumn<Seller, String> namaTokoColumn;
    @FXML private TableColumn<Seller, String> alamatColumn;
    @FXML private TableColumn<Seller, String> noHPColumn;
    @FXML private TableColumn<Seller, String> usernameColumn;

    private final SellerDAO dao = new SellerDAO();
    private final ObservableList<Seller> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        namaTokoColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaToko()));
        alamatColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAlamatToko()));
        noHPColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNoHPToko()));
        usernameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));
        sellerTable.setItems(data);

        sellerTable.getSelectionModel().selectedItemProperty().addListener((obs, old, s) -> {
            if (s == null) return;
            namaTokoField.setText(s.getNamaToko());
            alamatTokoField.setText(s.getAlamatToko());
            noHPTokoField.setText(s.getNoHPToko());
            usernameField.setText(s.getUsername());
            passwordField.clear(); // hash tidak pernah ditampilkan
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

    // ============================ CREATE ============================
    @FXML
    private void handleSubmit() {
        Seller s = bacaForm(null);
        if (s == null) return;
        try {
            dao.insert(s);
            data.add(s);
            clearForm();
        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanErrorDatabase("Gagal menyimpan seller", e);
        }
    }

    // ============================ UPDATE ============================
    @FXML
    private void handleUpdate() {
        Seller selected = sellerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.warning("Pilih satu baris di tabel yang ingin diubah.");
            return;
        }
        Seller updated = bacaForm(selected);
        if (updated == null) return;
        if (!Dialogs.confirm("Yakin ingin mengubah data seller ini?")) return;
        try {
            if (dao.update(updated)) {
                data.set(data.indexOf(selected), updated);

                // Kalau yang diubah adalah akun yang sedang login, sesi ikut diperbarui.
                Seller login = Session.getSeller();
                if (login != null && login.getId() == updated.getId()) {
                    Session.setSeller(updated);
                }
                clearForm();
            } else {
                Dialogs.error("Error", "Data tidak berhasil diubah.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanErrorDatabase("Gagal mengubah seller", e);
        }
    }

    // ============================ DELETE ============================
    @FXML
    private void handleDelete() {
        Seller selected = sellerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.warning("Pilih satu baris di tabel yang ingin dihapus.");
            return;
        }

        Seller login = Session.getSeller();
        if (login != null && login.getId() == selected.getId()) {
            Dialogs.warning("Akun yang sedang dipakai login tidak bisa dihapus.");
            return;
        }

        if (!Dialogs.confirm("Yakin ingin menghapus seller \"" + selected.getNamaToko() + "\"?")) return;
        try {
            if (dao.delete(selected.getId())) {
                data.remove(selected);
                clearForm();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            Dialogs.error("Tidak bisa dihapus",
                    "Seller ini sudah punya pesanan, hapus dulu pesanannya.\n\n" + e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        sellerTable.getSelectionModel().clearSelection();
        clearForm();
    }

    private void clearForm() {
        namaTokoField.clear();
        alamatTokoField.clear();
        noHPTokoField.clear();
        usernameField.clear();
        passwordField.clear();
    }

    /**
     * Membaca dan memvalidasi form. Null jika tidak valid.
     * lama == null artinya seller baru (password wajib diisi).
     * Saat mengubah, password yang dikosongkan berarti password lama tetap dipakai.
     */
    private Seller bacaForm(Seller lama) {
        String namaToko = namaTokoField.getText().trim();
        String alamat = alamatTokoField.getText().trim();
        String noHP = noHPTokoField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (namaToko.isEmpty() || namaToko.length() > 60)
            return gagal("Nama toko wajib diisi (maksimal 60 karakter).");
        if (alamat.isEmpty() || alamat.length() > 100)
            return gagal("Alamat toko wajib diisi (maksimal 100 karakter).");
        if (!noHP.matches("\\d{1,20}"))
            return gagal("Nomor HP hanya boleh berisi angka.");
        if (!username.matches("[a-zA-Z0-9._@-]{3,50}"))
            return gagal("Username 3-50 karakter: huruf, angka, titik, garis bawah, @, atau tanda -.");

        String hash;
        if (password.isEmpty()) {
            if (lama == null) return gagal("Password wajib diisi untuk seller baru.");
            hash = lama.getPassword(); // tidak diganti
        } else {
            if (password.length() < PASSWORD_MIN)
                return gagal("Password minimal " + PASSWORD_MIN + " karakter.");
            hash = PasswordUtil.hash(password);
        }

        int id = (lama == null) ? 0 : lama.getId();
        return new Seller(id, namaToko, alamat, noHP, username, hash);
    }

    private Seller gagal(String pesan) {
        Dialogs.warning(pesan);
        return null;
    }

    private void tampilkanErrorDatabase(String judul, SQLException e) {
        if ("23505".equals(e.getSQLState())) { // unique_violation
            Dialogs.warning("Username sudah dipakai seller lain. Gunakan username yang berbeda.");
        } else {
            Dialogs.error("Database Error", judul + ": " + e.getMessage());
        }
    }
}
