package main.java.view;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;
import main.java.controller.Refreshable;
import main.java.model.Seller;

/** Kerangka jendela utama (main_window.fxml): sidebar navigasi + TabPane. */
public class DashboardView {
    @FXML private TabPane tabPane;
    @FXML private Label welcomeLabel;
    @FXML private Label tokoLabel;

    private final Map<String, Tab> openTabs = new HashMap<>();

    public void setCurrentUser(Seller seller) {
        welcomeLabel.setText("Hi, " + seller.getNamaToko());
        tokoLabel.setText("Penjual");
        handleOpenPenjualan(); // tab pertama yang langsung terbuka
    }

    @FXML private void handleOpenPenjualan() { openTab("penjualan", "Penjualan", "/main/resources/penjualan_view.fxml"); }
    @FXML private void handleOpenBuyer() { openTab("buyer", "Kelola Buyer", "/main/resources/buyer_table.fxml"); }
    @FXML private void handleOpenSeller() { openTab("seller", "Kelola Seller", "/main/resources/seller_table.fxml"); }
    @FXML private void handleOpenKatalog() { openTab("katalog", "Katalog Produk", "/main/resources/produk_katalog_table.fxml"); }
    @FXML private void handleOpenProduk() { openTab("produk", "Item Terjual", "/main/resources/produk_table.fxml"); }
    @FXML private void handleOpenMetode() { openTab("metode", "Metode Pembayaran", "/main/resources/metode_table.fxml"); }

    @FXML
    private void handleLogout() {
        try {
            Stage dashboardStage = (Stage) tabPane.getScene().getWindow();
            ViewUtil.openLogin(new Stage());
            dashboardStage.close();
        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Gagal membuka form login: " + e.getMessage()).showAndWait();
        }
    }

    private void openTab(String key, String title, String fxmlFile) {
        Tab existing = openTabs.get(key);
        if (existing != null && tabPane.getTabs().contains(existing)) {
            tabPane.getSelectionModel().select(existing);
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(ViewUtil.resolveResource(fxmlFile));
            Parent content = loader.load();

            Tab tab = new Tab(title, content);
            tab.setOnClosed(e -> openTabs.remove(key));
            openTabs.put(key, tab);
            tabPane.getTabs().add(tab);
            tabPane.getSelectionModel().select(tab);

            // Data tab dimuat ulang setiap kali dipilih, supaya perubahan di tab lain ikut terlihat
            Object controller = loader.getController();
            if (controller instanceof Refreshable) {
                Refreshable refreshable = (Refreshable) controller;
                tab.setOnSelectionChanged(e -> {
                    if (tab.isSelected()) refreshable.refresh();
                });
            }
        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Gagal membuka " + title + ": " + e.getMessage()).showAndWait();
        }
    }
}
