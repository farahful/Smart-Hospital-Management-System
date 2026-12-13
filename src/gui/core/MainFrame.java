public class MainFrame{
private final PharmacyService pharmacyService;
private final PrescriptionService prescriptionService;
private final InventoryService inventoryService;
private final PatientService patientService;
private final ConsultationService consultationService;
private final DashboardService dashboardService;
private final ReportService reportService;
private PrescriptionPanel prescriptionPanel;


public MainFrame(AuthService auth, HospitalFacade facade,
                 PharmacyService pharmacyService, PrescriptionService prescriptionService,
                 InventoryService inventoryService, PatientService patientService,
                 ConsultationService consultationService,
                 DashboardService dashboardService, ReportService reportService
                ) {
    this.auth = auth;
    this.pharmacyService = pharmacyService;
    this.prescriptionService = prescriptionService;
    this.inventoryService = inventoryService;
    this.patientService = patientService;
    this.consultationService = consultationService;
    this.dashboardService = dashboardService;
    this.reportService = reportService;
    buildPanels();
}


private void buildPanels() {
   
    prescriptionPanel = new PrescriptionPanel(this, prescriptionService, inventoryService,
            patientService, consultationService);
    addPanel(PRESCRIPTION, prescriptionPanel);
    addPanel(PHARMACY, new PharmacyPanel(this, pharmacyService, inventoryService, auth));
    addPanel(DASHBOARD, new DashboardPanel(this, dashboardService, auth));
    addPanel(REPORTS, new ReportsPanel(this, reportService));
}


private void addPanel(String name, Pane panel) {
    panel.setVisible(false);
    cards.getChildren().add(panel);
    panels.put(name, panel);
}

public void openPrescription(String consultationId) {
    prescriptionPanel.setConsultation(consultationId);
    showPanel(PRESCRIPTION);
}

public void showPanel(String name) {
    if (!auth.hasPermission(name)) {
        Theme.showError(getScene().getWindow(), "You do not have access to this screen.");
        return;
    }
    Pane target = panels.get(name);
    if (target == null) {
        return;
    }
    panels.values().forEach(p -> p.setVisible(false));
    target.setVisible(true);
    if (target instanceof Refreshable r) {
        r.refresh();
    }
}
}
