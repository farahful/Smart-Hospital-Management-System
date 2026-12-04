package gui.core;

import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Window;

public final class Theme {
    private Theme() {}

    public static final Color PRIMARY    = Color.web("#1F3A5F");
    public static final Color ACCENT     = Color.web("#2A9D8F");
    public static final Color BACKGROUND = Color.web("#F4F6F8");
    public static final Color SURFACE    = Color.web("#FFFFFF");
    public static final Color TEXT       = Color.web("#212529");
    public static final Color SUCCESS    = Color.web("#2E7D32");
    public static final Color DANGER     = Color.web("#C62828");
    public static final Color WARNING    = Color.web("#F9A825");
    public static final Color SELECTION  = Color.web("#CFE8E5");

    public static final Font BODY_FONT  = Font.font("Segoe UI", 14);
    public static final Font LABEL_FONT = Font.font("Segoe UI", 14);
    public static final Font TITLE_FONT = Font.font("Segoe UI", 22);

    public static void styleButton(Button b) { /* TODO [FA] */ }
    public static void styleDangerButton(Button b) { /* TODO [FA] */ }
    public static void styleTable(TableView<?> t) { /* TODO [FA] */ }
    public static void styleField(Control c) { /* TODO [FA] */ }
    public static HBox createHeader(String title) { /* TODO [FA] */ return null; }
    public static void showError(Window owner, String message) { /* TODO [FA] */ }
    public static void showInfo(Window owner, String message) { /* TODO [FA] */ }
    public static void showWarning(Window owner, String message) { /* TODO [FA] */ }
    public static boolean confirm(Window owner, String message) { /* TODO [FA] */ return false; }
}