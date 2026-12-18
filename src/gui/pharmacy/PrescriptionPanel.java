package gui.pharmacy;

import exception.HospitalException;
import gui.core.MainFrame;
import gui.core.Refreshable;
import gui.core.Theme;
import model.clinic.Consultation;
import model.people.Patient;
import model.pharmacy.Medicine;
import model.pharmacy.Prescription;
import model.pharmacy.PrescriptionItem;
import service.clinic.ConsultationService;
import service.people.PatientService;
import service.pharmacy.InventoryService;
import service.pharmacy.PrescriptionService;
import util.Validator;

import java.util.ArrayList;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class PrescriptionPanel extends VBox implements Refreshable {

    private final MainFrame frame;
    private final PrescriptionService ps;
    private final InventoryService inv;
    private final PatientService patientService;
    private final ConsultationService consultationService;
    private String currentConsultationId;
    private Patient patient;
    private String doctorId;

    private final ObservableList<PrescriptionItem> items = FXCollections.observableArrayList();
    private final Label patientLabel = new Label("No consultation selected");
    private final Label totalLabel = new Label();
    private final ComboBox<Medicine> medicineCombo = new ComboBox<>();
    private final TextField dosageField = new TextField();
    private final TextField frequencyField = new TextField();
    private final TextField durationField = new TextField();
    private final TextField quantityField = new TextField();
    private final TextField instructionsField = new TextField();
    private final TableView<PrescriptionItem> itemsTable = new TableView<>(items);

    public PrescriptionPanel(MainFrame frame, PrescriptionService ps, InventoryService inv,
                             PatientService patientService, ConsultationService consultationService) {
        this.frame = frame;
        this.ps = ps;
        this.inv = inv;
        this.patientService = patientService;
        this.consultationService = consultationService;
        initUI();
    }

    private void initUI() {
        dosageField.setPromptText("Dosage, e.g. 500 mg");
        frequencyField.setPromptText("Frequency");
        durationField.setPromptText("Days");
        quantityField.setPromptText("Quantity");
        instructionsField.setPromptText("Instructions (optional)");
        medicineCombo.setPromptText("Medicine");

        itemsTable.getColumns().add(PharmacyPanel.column("Medicine", PrescriptionItem::getMedicineName));
        itemsTable.getColumns().add(PharmacyPanel.column("Dosage", PrescriptionItem::getDosage));
        itemsTable.getColumns().add(PharmacyPanel.column("Frequency", PrescriptionItem::getFrequency));
        itemsTable.getColumns().add(PharmacyPanel.column("Days", i -> String.valueOf(i.getDurationDays())));
        itemsTable.getColumns().add(PharmacyPanel.column("Qty", i -> String.valueOf(i.getQuantity())));
        itemsTable.getColumns().add(PharmacyPanel.column("Subtotal",
                i -> String.format("%.2f EGP", i.getSubtotal())));
        itemsTable.setPlaceholder(new Label("Add a medicine to start the prescription"));
        Theme.styleTable(itemsTable);

        Button add = new Button("Add item");
        Button remove = new Button("Remove item");
        Button save = new Button("Save prescription");
        Button back = new Button("Back");
        Theme.styleButton(add);
        Theme.styleDangerButton(remove);
        Theme.styleButton(save);
        Theme.styleButton(back);
        add.setOnAction(e -> onAddItem());
        remove.setOnAction(e -> onRemoveItem());
        save.setOnAction(e -> onSave());
        back.setOnAction(e -> frame.showPanel(MainFrame.CONSULTATION));

        FlowPane form = new FlowPane(10, 10, medicineCombo, dosageField, frequencyField,
                durationField, quantityField, instructionsField, add);
        setSpacing(10);
        setPadding(new Insets(20));
        getChildren().addAll(Theme.createHeader("Prescription"), patientLabel, form, itemsTable,
                totalLabel, new HBox(10, remove, save, back));
        VBox.setVgrow(itemsTable, Priority.ALWAYS);
        updateTotal();
    }

    @Override
    public void refresh() {
        medicineCombo.getItems().setAll(inv.getAll().stream().filter(m -> !m.isExpired()).toList());
    }

    public void setConsultation(String consultationId) {
        currentConsultationId = consultationId;
        Consultation c = consultationService.findById(consultationId);
        patient = (c == null) ? null : patientService.findById(c.getPatientId());
        doctorId = (c == null) ? null : c.getDoctorId();
        items.clear();
        updateTotal();
        if (patient == null) {
            patientLabel.setText("No consultation selected");
            return;
        }
        patientLabel.setText(patient.getFullName() + "   Allergies: "
                + (patient.getAllergies().isEmpty() ? "none" : String.join(", ", patient.getAllergies())));
        patientLabel.setTextFill(patient.getAllergies().isEmpty() ? Theme.TEXT : Theme.DANGER);
        refresh();
    }

    private void onAddItem() {
        Medicine m = medicineCombo.getValue();
        if (patient == null || m == null) {
            Theme.showError(getScene().getWindow(), "Select a consultation and a medicine first");
            return;
        }
        try {
            ps.checkAllergy(patient, m);
            int days = Validator.parseInt(durationField.getText(), "Days");
            int qty = Validator.parseInt(quantityField.getText(), "Quantity");
            Validator.validateDosage(dosageField.getText(), frequencyField.getText(), days, qty);
            if (items.stream().anyMatch(i -> i.getMedicineId().equals(m.getId()))) {
                Theme.showWarning(getScene().getWindow(), m.getName() + " is already in the list");
                return;
            }
            PrescriptionItem item = new PrescriptionItem(m.getId(), m.getName(), m.getPrice(),
                    dosageField.getText(), frequencyField.getText(), days, qty);
            item.setInstructions(instructionsField.getText());
            items.add(item);
            updateTotal();
            for (TextField f : new TextField[] {dosageField, frequencyField, durationField,
                    quantityField, instructionsField}) {
                f.clear();
            }
        } catch (HospitalException e) {
            Theme.showWarning(getScene().getWindow(), e.getMessage());
        }
    }

    private void onRemoveItem() {
        int row = itemsTable.getSelectionModel().getSelectedIndex();
        if (row >= 0) {
            items.remove(row);
            updateTotal();
        }
    }

    private void onSave() {
        if (patient == null) {
            Theme.showError(getScene().getWindow(), "No consultation selected");
            return;
        }
        try {
            ps.createPrescription(currentConsultationId, patient.getId(), doctorId,
                    new ArrayList<>(items), "");
            items.clear();
            updateTotal();
            Theme.showInfo(getScene().getWindow(), "Prescription saved. Sent to pharmacy.");
        } catch (HospitalException e) {
            Theme.showError(getScene().getWindow(), e.getMessage());
        }
    }

    private void updateTotal() {
        double total = items.stream().mapToDouble(PrescriptionItem::getSubtotal).sum();
        totalLabel.setText(String.format("Total: %.2f EGP", total));
    }
}
