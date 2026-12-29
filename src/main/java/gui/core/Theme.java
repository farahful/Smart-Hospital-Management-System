package gui.core;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Window;

import java.net.URL;
import java.util.Optional;

public final class Theme {
    private Theme() {}

    // color palette
    public static final Color PRIMARY    = Color.web("#1E1233");
    public static final Color ACCENT     = Color.web("#7C3AED");
    public static final Color BACKGROUND = Color.web("#F8F6FC");
    public static final Color SURFACE    = Color.web("#FFFFFF");
    public static final Color TEXT       = Color.web("#1F1633");
    public static final Color SUCCESS    = Color.web("#10B981");
    public static final Color DANGER     = Color.web("#E11D48");
    public static final Color WARNING    = Color.web("#F59E0B");
    public static final Color SELECTION  = Color.web("#EDE9FE");

    public static final Font BODY_FONT  = Font.font("Segoe UI", 14);
    public static final Font LABEL_FONT = Font.font("Segoe UI", FontWeight.SEMI_BOLD, 13);
    public static final Font TITLE_FONT = Font.font("Segoe UI", FontWeight.BOLD, 22);

    // css
    public static void apply(Scene scene) {
        URL css = Theme.class.getResource("theme.css");
        if(css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
    }


    // buttons
    public static void styleButton(Button b) {
        b.getStyleClass().add("btn-primary");
    }
    public static void styleDangerButton(Button b) {
       b.getStyleClass().add("btn-danger");
    }


    // ui
    public static void styleTable(TableView<?> t) {
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        t.getStyleClass().add("data-table");
    }
    public static void styleField(Node c) {
        c.getStyleClass().add("input-field");
    }
    public static HBox createHeader(String title) {
        Region accent = new Region();
        accent.getStyleClass().add("header-accent");

        Label lbl = new Label(title);
        lbl.getStyleClass().add("page-title");

        HBox header = new HBox(12, accent, lbl);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("page-header");
        return header;
    }

    // pop-ups
    public static void showError(Window owner, String message) {
        showAlert(Alert.AlertType.ERROR, owner, "Error", message);
    }
    public static void showInfo(Window owner, String message) {
        showAlert(Alert.AlertType.INFORMATION, owner, "Information", message);
    }
    public static void showWarning(Window owner, String message) {
        showAlert(Alert.AlertType.WARNING, owner, "Warning", message);
    }
    public static boolean confirm(Window owner, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        if(owner != null) {
            alert.initOwner(owner);
        }
        alert.setTitle("Confirm");
        alert.setHeaderText(null);
        alert.setContentText(message);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
    private static void showAlert(Alert.AlertType type, Window owner, String title, String message) {
        Alert alert = new Alert(type);
        if(owner != null && owner.getScene() != null) {
            alert.initOwner(owner);
        }
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}