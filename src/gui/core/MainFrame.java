package gui.core;

import com.sun.tools.javac.Main;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pattern.facade.HospitalFacade;
import service.people.AuthService;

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

    private final Stage stage;
    private final Scene scene;
    private final BorderPane root;
    private final BorderPane workspaceShell;
    private final StackPane container;
    private final VBox sidebar;
    private final Map<String, Pane> panels = new LinkedHashMap<>();
    private final Map<String, Button> navButtons = new LinkedHashMap<>();
    private final AuthService auth;
    private final HospitalFacade facade;

    public MainFrame(Stage stage, AuthService auth, HospitalFacade facade) {
        this.stage = stage;
        this.auth = auth;
        this.facade = facade;
        this.root = new BorderPane();
        this.container = new StackPane();
        this.sidebar = new VBox();

        root.setLeft(sidebar);
        root.setCenter(container);
        buildPanels();

        this.scene = new Scene(root, 1280, 700);
        Theme.apply(scene);

        stage.setTitle("Smart Hospital Management System");
        stage.setMinWidth(1040);
        stage.setMinHeight(680);
        stage.setScene(scene);
        stage.show();
    }

    private void buildPanels() {
        // placeholder for panels
    }
    private void registerPanel(String name, Pane panel) {
        panels.put(name, panel);
    }
    public void showPanel(String name) {
        Pane panel = panels.get(name);
        if(panel == null) {
            return;
        }
        container.getChildren().setAll(panel);
        if(panel instanceof Refreshable refreshable) {
            refreshable.refresh();
        }
    }

    public void onLoginSuccess() { // should add worker as parameter
        // placeholder for worker check
        showPanel(DASHBOARD);
    }
    public void logout() {
        if(Theme.confirm(stage, "Are you sure you want to log out?")) {
            showPanel(LOGIN);
        }
    }
}