package main.java.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

final class Dialogs {
    private Dialogs() {
    }

    static void warning(String message) {
        Alert a = new Alert(Alert.AlertType.WARNING, message);
        a.setHeaderText(null);
        a.showAndWait();
    }

    static void error(String title, String message) {
        Alert a = new Alert(Alert.AlertType.ERROR, message);
        a.setTitle(title);
        a.setHeaderText(null);
        a.showAndWait();
    }

    static void info(String title, String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, message);
        a.setTitle(title);
        a.setHeaderText(null);
        a.showAndWait();
    }

    static boolean confirm(String message) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        a.setHeaderText(null);
        return a.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }
}
