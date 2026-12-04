package gui.core;

import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame {
    public static final String LOGIN         = "LOGIN";
    public static final String DASHBOARD     = "DASHBOARD";
    public static final String WORKERS       = "WORKERS";
    public static final String PATIENTS      = "PATIENTS";
    public static final String DOCTORS_DEPTS = "DOCTORS_DEPTS";
    public static final String APPOINTMENTS  = "APPOINTMENTS";
    public static final String CHECKIN       = "CHECKIN";
    public static final String QUEUE         = "QUEUE";
    public static final String CONSULTATION  = "CONSULTATION";
    public static final String PRESCRIPTION  = "PRESCRIPTION";
    public static final String PHARMACY      = "PHARMACY";
    public static final String BILLING       = "BILLING";
    public static final String REPORTS       = "REPORTS";
    public static final String DIRECTORY     = "DIRECTORY";

    private Stage stage;
    private Scene scene;
    private BorderPane root;
    private StackPane container;
    private VBox sidebar;
    private final Map<String, Pane> panels = new LinkedHashMap<>();

    public MainFrame(Stage stage) {
        this.stage = stage;
        // TODO [FA]: inject AuthService, HospitalFacade, and services; init Scene & buildPanels()
    }

    private void buildPanels() {
        // === [A] LOGIN, WORKERS, PATIENTS, DOCTORS_DEPTS ===

        // === [N] APPOINTMENTS, CHECKIN, QUEUE, CONSULTATION, DIRECTORY ===

        // === [FE] PRESCRIPTION, PHARMACY, DASHBOARD, REPORTS ===

        // === [FA] BILLING ===
    }

    public void registerPanel(String name, Pane panel) {
        // TODO [FA]
    }

    public void showPanel(String name) {
        // TODO [FA]
    }

    public void onLoginSuccess(Object worker) {
        // TODO [FA]
    }

    public void logout() {
        // TODO [FA]
    }
}