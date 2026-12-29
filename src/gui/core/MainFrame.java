package gui.core;

import gui.billing.BillingPanel;
import gui.clinic.AppointmentPanel;
import gui.clinic.CheckInPanel;
import gui.clinic.ConsultationPanel;
import gui.clinic.DirectoryPanel;
import gui.clinic.QueueDisplayPanel;
import gui.people.DoctorDepartmentPanel;
import gui.people.LoginPanel;
import gui.people.PatientPanel;
import gui.people.WorkerPanel;
import gui.pharmacy.DashboardPanel;
import gui.pharmacy.PharmacyPanel;
import gui.pharmacy.PrescriptionPanel;
import gui.pharmacy.ReportsPanel;
import javafx.geometry.Pos;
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
import model.staff.Role;
import model.staff.Worker;
import pattern.facade.HospitalFacade;
import service.billing.BillingService;
import service.clinic.AppointmentService;
import service.clinic.CheckInService;
import service.clinic.ConsultationService;
import service.clinic.PatientDirectory;
import service.clinic.QueueManager;
import service.people.AuthService;
import service.people.DepartmentService;
import service.people.DoctorService;
import service.people.PatientService;
import service.people.WorkerService;
import service.pharmacy.DashboardService;
import service.pharmacy.InventoryService;
import service.pharmacy.PharmacyService;
import service.pharmacy.PrescriptionService;
import service.pharmacy.ReportService;

import java.util.LinkedHashMap;
import java.util.Map;

// root JavaFX BorderPane holding the role filtered sidebar, top bar, and StackPane of all screens
public class MainFrame extends BorderPane {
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

    private final StackPane cards = new StackPane();
    private final BorderPane container = new BorderPane();
    private final VBox sidebar = new VBox();
    private final VBox navList = new VBox(3);
    private final Map<String, Pane> panels = new LinkedHashMap<>();
    private final Map<String, Button> navButtons = new LinkedHashMap<>();

    private final AuthService auth;
    private final HospitalFacade facade;
    private final WorkerService workerService;
    private final PatientService patientService;
    private final DoctorService doctorService;
    private final DepartmentService departmentService;
    private final AppointmentService appointmentService;
    private final CheckInService checkInService;
    private final QueueManager queueManager;
    private final ConsultationService consultationService;
    private final PatientDirectory patientDirectory;
    private final InventoryService inventoryService;
    private final PrescriptionService prescriptionService;
    private final PharmacyService pharmacyService;
    private final DashboardService dashboardService;
    private final ReportService reportService;
    private final BillingService billingService;

    private PrescriptionPanel prescriptionPanel;
    private Label topTitleLabel;
    private Label userNameLabel;
    private Label userRoleLabel;

    public MainFrame(AuthService auth, HospitalFacade facade,
                     WorkerService workerService, PatientService patientService,
                     DoctorService doctorService, DepartmentService departmentService,
                     AppointmentService appointmentService, CheckInService checkInService,
                     QueueManager queueManager, ConsultationService consultationService,
                     PatientDirectory patientDirectory, InventoryService inventoryService,
                     PrescriptionService prescriptionService, PharmacyService pharmacyService,
                     DashboardService dashboardService, ReportService reportService,
                     BillingService billingService) {
        this.auth = auth;
        this.facade = facade;
        this.workerService = workerService;
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.departmentService = departmentService;
        this.appointmentService = appointmentService;
        this.checkInService = checkInService;
        this.queueManager = queueManager;
        this.consultationService = consultationService;
        this.patientDirectory = patientDirectory;
        this.inventoryService = inventoryService;
        this.prescriptionService = prescriptionService;
        this.pharmacyService = pharmacyService;
        this.dashboardService = dashboardService;
        this.reportService = reportService;
        this.billingService = billingService;

        initShell();
        buildPanels();
        showPanel(LOGIN);
    }

    private void initShell() {
        Label icon = new Label("+");
        icon.getStyleClass().add("brand-icon");

        Label appName = new Label("Smart Hospital");
        appName.getStyleClass().add("brand-title");

        Label appSub = new Label("MANAGEMENT SYSTEM");
        appSub.getStyleClass().add("brand-sub");

        HBox brandBox = new HBox(11, icon, new VBox(1, appName, appSub));
        brandBox.setAlignment(Pos.CENTER_LEFT);
        brandBox.getStyleClass().add("brand-box");

        ScrollPane navScroll = new ScrollPane(navList);
        navScroll.setFitToWidth(true);
        navScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        navScroll.getStyleClass().add("nav-scroll");
        VBox.setVgrow(navScroll, Priority.ALWAYS);

        userNameLabel = new Label("Not Signed In");
        userNameLabel.getStyleClass().add("user-name");

        userRoleLabel = new Label("");
        userRoleLabel.getStyleClass().add("user-role");

        Button logoutBtn = new Button("Logout");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.getStyleClass().add("logout-btn");
        logoutBtn.setOnAction(e -> logout());

        VBox footer = new VBox(4, userNameLabel, userRoleLabel, logoutBtn);
        footer.getStyleClass().add("user-box");

        sidebar.getChildren().addAll(brandBox, navScroll, footer);
        sidebar.setPrefWidth(242);
        sidebar.getStyleClass().add("sidebar");

        topTitleLabel = new Label("Dashboard");
        topTitleLabel.getStyleClass().add("top-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statusPill = new Label("● System Online");
        statusPill.getStyleClass().add("status-pill");

        HBox topBar = new HBox(12, topTitleLabel, spacer, statusPill);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.getStyleClass().add("top-bar");

        cards.getStyleClass().add("workspace");
        container.setTop(topBar);
        container.setCenter(cards);
        setCenter(container);
    }

    private void buildPanels() {
        // People panels
        addPanel(LOGIN, new LoginPanel(this, auth));
        addPanel(WORKERS, new WorkerPanel(this, workerService));
        addPanel(PATIENTS, new PatientPanel(this, patientService));
        addPanel(DOCTORS_DEPTS, new DoctorDepartmentPanel(this, doctorService, departmentService));

        // Clinic panels
        addPanel(APPOINTMENTS, new AppointmentPanel(this, appointmentService, patientService, doctorService));
        addPanel(CHECKIN, new CheckInPanel(this, checkInService, appointmentService, patientService, doctorService));
        addPanel(QUEUE, new QueueDisplayPanel(this, queueManager, doctorService, auth));
        addPanel(CONSULTATION, new ConsultationPanel(this, consultationService, patientService, queueManager, facade, auth));
        addPanel(DIRECTORY, new DirectoryPanel(this, patientDirectory));

        // Pharmacy & Report panels
        prescriptionPanel = new PrescriptionPanel(this, prescriptionService, inventoryService, patientService, consultationService);
        addPanel(PRESCRIPTION, prescriptionPanel);
        addPanel(PHARMACY, new PharmacyPanel(this, pharmacyService, inventoryService, auth));
        addPanel(DASHBOARD, new DashboardPanel(this, dashboardService, auth));
        addPanel(REPORTS, new ReportsPanel(this, reportService));

        // Billing panel
        addPanel(BILLING, new BillingPanel(this, billingService, auth));
    }

    private void addPanel(String name, Pane panel) {
        panel.setVisible(false);
        panel.setManaged(false);
        cards.getChildren().add(panel);
        panels.put(name, panel);
    }

    public AuthService getAuth() {
        return auth;
    }

    public PrescriptionPanel getPrescriptionPanel() {
        return prescriptionPanel;
    }

    public void openPrescription(String consultationId) {
        if (prescriptionPanel != null) {
            prescriptionPanel.setConsultation(consultationId);
        }
        showPanel(PRESCRIPTION);
    }

    public void showPanel(String name) {
        Pane target = panels.get(name);
        if (target == null) {
            return;
        }
        if (!LOGIN.equals(name) && auth != null && !auth.hasPermission(name)) {
            Theme.showError(getScene() != null ? getScene().getWindow() : null,
                    "You do not have permission to open this screen.");
            return;
        }

        // hiding panels via setVisible(false) also stops DashboardPanel's 30s auto-refresh timer
        for (Pane p : panels.values()) {
            p.setVisible(false);
            p.setManaged(false);
        }

        if (LOGIN.equals(name)) {
            setLeft(null);
            container.getTop().setVisible(false);
            container.getTop().setManaged(false);
        } else {
            setLeft(sidebar);
            container.getTop().setVisible(true);
            container.getTop().setManaged(true);

            Button activeBtn = navButtons.get(name);
            topTitleLabel.setText(activeBtn != null ? activeBtn.getText() : name);
            for (Map.Entry<String, Button> entry : navButtons.entrySet()) {
                entry.getValue().getStyleClass().remove("active");
                if (entry.getKey().equals(name)) {
                    entry.getValue().getStyleClass().add("active");
                }
            }
        }

        target.setVisible(true);
        target.setManaged(true);
        if (target instanceof Refreshable refreshable) {
            refreshable.refresh();
        }
    }

    // rebuilds sidebar buttons for the logged-in worker's role and opens their default home panel
    public void onLoginSuccess(Worker w) {
        userNameLabel.setText(w.getFullName());
        userRoleLabel.setText(w.getRole().getLabel());

        buildRoleSidebar(w.getRole());

        String firstAllowed = w.getRole().canAccess(DASHBOARD)
                ? DASHBOARD
                : navButtons.keySet().stream().findFirst().orElse(LOGIN);
        showPanel(firstAllowed);
    }

    public void logout() {
        if (getScene() != null && !Theme.confirm(getScene().getWindow(), "Are you sure you want to log out?")) {
            return;
        }
        if (auth != null) {
            auth.logout();
        }
        navList.getChildren().clear();
        navButtons.clear();
        showPanel(LOGIN);
    }

    private void buildRoleSidebar(Role role) {
        navList.getChildren().clear();
        navButtons.clear();

        addNavGroup(role, "OVERVIEW",
                new String[][]{{DASHBOARD, "Dashboard"}});
        addNavGroup(role, "PEOPLE",
                new String[][]{{PATIENTS, "Patients"}, {WORKERS, "Staff & Workers"}, {DOCTORS_DEPTS, "Doctors & Depts"}});
        addNavGroup(role, "CLINICAL",
                new String[][]{{APPOINTMENTS, "Appointments"}, {CHECKIN, "Check-In"}, {QUEUE, "Waiting Queue"},
                        {CONSULTATION, "Consultations"}, {DIRECTORY, "Patient Directory"}});
        addNavGroup(role, "PHARMACY",
                new String[][]{{PRESCRIPTION, "Prescriptions"}, {PHARMACY, "Pharmacy Stock"}});
        addNavGroup(role, "FINANCE & REPORTS",
                new String[][]{{BILLING, "Billing & Payments"}, {REPORTS, "Reports"}});
    }

    private void addNavGroup(Role role, String title, String[][] items) {
        boolean headerAdded = false;
        for (String[] item : items) {
            if (!role.canAccess(item[0])) {
                continue;
            }
            if (!headerAdded) {
                Label lbl = new Label(title);
                lbl.getStyleClass().add("nav-section");
                navList.getChildren().add(lbl);
                headerAdded = true;
            }
            Button btn = new Button(item[1]);
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.getStyleClass().add("nav-btn");
            btn.setOnAction(e -> showPanel(item[0]));
            navButtons.put(item[0], btn);
            navList.getChildren().add(btn);
        }
    }
}