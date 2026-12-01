package main.java.view;

import java.io.IOException;
import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import main.java.database.SellerDAO;
import main.java.model.Seller;

public class LoginView {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final SellerDAO dao = new SellerDAO();

    @FXML
    private void handleLogin() {
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Username dan password wajib diisi.");
            return;
        }

        try {
            Seller seller = dao.login(username, password);
            if (seller == null) {
                errorLabel.setText("Username atau password salah.");
                passwordField.clear();
                return;
            }
            // Buka dashboard dulu, baru tutup login
            Stage loginStage = (Stage) usernameField.getScene().getWindow();
            ViewUtil.openDashboard(new Stage(), seller);
            loginStage.close();
        } catch (SQLException ex) {
            errorLabel.setText("Koneksi database gagal: " + ex.getMessage());
            ex.printStackTrace();
        } catch (IOException ex) {
            errorLabel.setText("Gagal membuka dashboard: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
