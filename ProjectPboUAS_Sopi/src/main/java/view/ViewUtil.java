package main.java.view;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import main.java.model.Seller;

/** Helper untuk memuat resource (FXML, CSS) dan membuka jendela Login / Dashboard. */
public final class ViewUtil {
    public static final String STYLE_CSS = "/main/resources/css/style.css";
    public static final String LOGIN_FXML = "/main/resources/login_form.fxml";
    public static final String MAIN_FXML = "/main/resources/main_window.fxml";

    private ViewUtil() {
    }

    /** Cari resource di classpath; jika tidak ada, coba langsung dari folder src. */
    public static URL resolveResource(String resourcePath) throws IOException {
        URL resource = ViewUtil.class.getResource(resourcePath);
        if (resource != null) {
            return resource;
        }
        String relativePath = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
        Path fallback = Paths.get("src", relativePath.replace('/', File.separatorChar));
        if (Files.exists(fallback)) {
            return fallback.toUri().toURL();
        }
        throw new IOException("Resource tidak ditemukan: " + resourcePath);
    }

    public static void openLogin(Stage stage) throws IOException {
        Parent root = new FXMLLoader(resolveResource(LOGIN_FXML)).load();
        Scene scene = new Scene(root, 460, 560);
        scene.getStylesheets().add(resolveResource(STYLE_CSS).toExternalForm());
        stage.setTitle("Sopi Indonesia - Login");
        stage.setScene(scene);
        stage.show();
    }

    public static void openDashboard(Stage stage, Seller seller) throws IOException {
        Session.setSeller(seller);
        FXMLLoader loader = new FXMLLoader(resolveResource(MAIN_FXML));
        Parent root = loader.load();
        DashboardView controller = loader.getController();
        controller.setCurrentUser(seller);

        Scene scene = new Scene(root, 1150, 740);
        scene.getStylesheets().add(resolveResource(STYLE_CSS).toExternalForm());
        stage.setTitle("Sopi Indonesia - " + seller.getNamaToko());
        stage.setScene(scene);
        stage.show();
    }
}
