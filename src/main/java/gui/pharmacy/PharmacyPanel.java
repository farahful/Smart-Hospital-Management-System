package gui.pharmacy;

import exception.HospitalException;
import gui.core.MainFrame;
import gui.core.Refreshable;
import gui.core.Theme;
import model.people.Patient;
import model.pharmacy.Medicine;
import model.pharmacy.Prescription;
import model.pharmacy.PrescriptionItem;
import model.staff.Doctor;
import service.people.AuthService;
import service.pharmacy.InventoryService;
import service.pharmacy.PharmacyService;
import util.Validator;

import java.util.List;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

public class PharmacyPanel extends BorderPane implements Refreshable {

    private final PharmacyService pharmacy;
    private final InventoryService inv;
    private final AuthService auth;

    private final TableView<Prescription> prescriptionTable = new TableView<>();
    private final TableView<Medicine> inventoryTable = new TableView<>();
    private final TextArea detailsArea = new TextArea();
    private final TextField nameField = field("Name");
    private final TextField genericField = field("Generic name");
    private final TextField categoryField = field("Category");
    private final TextField priceField = field("Price");
    private final TextField quantityField = field("Quantity");
    private final TextField reorderField = field("Reorder level");
    private final TextField expiryField = field("Expiry yyyy-MM-dd");
    private final TextField contraField = field("Contraindications ( ; )");
    private final TextField restockField = field("Restock quantity");

    private interface Action {
        void run() throws HospitalException;
    }

    public PharmacyPanel(MainFrame frame, PharmacyService pharmacy, InventoryService inv,
                         AuthService auth) {
        this.pharmacy = pharmacy;
        this.inv = inv;
        this.auth = auth;
        initUI();
    }

    static <T> TableColumn<T, String> column(String title, Function<T, String> value) {
        TableColumn<T, String> col = new TableColumn<>(title);
        col.setCellValueFactory(d -> new SimpleStringProperty(value.apply(d.getValue())));
        return col;
    }

    private void initUI() {
        prescriptionTable.getColumns().add(column("ID", Prescription::getId));
        prescriptionTable.getColumns().add(column("Patient", Prescription::getPatientId));
        prescriptionTable.getColumns().add(column("Doctor", Prescription::getDoctorId));
        prescriptionTable.getColumns().add(column("Date", p -> p.getDate().toString()));
        prescriptionTable.getColumns().add(column("Items", p -> String.valueOf(p.getItems().size())));
        prescriptionTable.getColumns().add(column("Status", p -> p.getStatus().getName()));
        prescriptionTable.setPlaceholder(new Label("No pending prescriptions"));
        prescriptionTable.getSelectionModel().selectedItemProperty()
                .addListener((o, a, p) -> onPrescriptionSelected());

        inventoryTable.getColumns().add(column("ID", Medicine::getId));
        inventoryTable.getColumns().add(column("Name", Medicine::getName));
        inventoryTable.getColumns().add(column("Qty", m -> String.valueOf(m.getQuantity())));
        inventoryTable.getColumns().add(column("Price", m -> String.format("%.2f EGP", m.getPrice())));
        inventoryTable.getColumns().add(column("Expiry", m -> m.getExpiryDate().toString()));
        inventoryTable.setRowFactory(t -> new TableRow<>() {
            @Override
            protected void updateItem(Medicine m, boolean empty) {
                super.updateItem(m, empty);
                Color c = (empty || m == null) ? null
                        : m.isExpired() ? Theme.DANGER : m.isLowStock() ? Theme.WARNING : null;
                setStyle(c == null ? "" : String.format("-fx-background-color: #%02X%02X%02X;",
                        (int) (c.getRed() * 255), (int) (c.getGreen() * 255), (int) (c.getBlue() * 255))
                        + (m.isExpired() ? " -fx-text-background-color: white;" : ""));
            }
        });
        inventoryTable.getSelectionModel().selectedItemProperty().addListener((o, a, m) -> fillForm(m));
        Theme.styleTable(prescriptionTable);
        Theme.styleTable(inventoryTable);
        detailsArea.setEditable(false);

        VBox first = new VBox(10, prescriptionTable, detailsArea, new HBox(10,
                button("Dispense all", this::onDispense),
                button("Dispense available", this::onDispensePartial)));
        VBox second = new VBox(10, inventoryTable,
                new FlowPane(10, 10, nameField, genericField, categoryField, priceField,
                        quantityField, reorderField, expiryField, contraField),
                new HBox(10, button("Add medicine", this::onAddMedicine),
                        button("Update medicine", this::onUpdateMedicine),
                        restockField, button("Restock", this::onRestock)));
        first.setPadding(new Insets(20));
        second.setPadding(new Insets(20));

        TabPane tabs = new TabPane(new Tab("Prescriptions", first), new Tab("Inventory", second));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        setTop(Theme.createHeader("Pharmacy"));
        setCenter(tabs);
    }

    @Override
    public void refresh() {
        prescriptionTable.getItems().setAll(pharmacy.getPendingPrescriptions());
        inventoryTable.getItems().setAll(inv.getAll());
        inventoryTable.refresh();
        onPrescriptionSelected();
    }

    private void onPrescriptionSelected() {
        Prescription p = prescriptionTable.getSelectionModel().getSelectedItem();
        if (p == null) {
            detailsArea.setText("Select a prescription to see its items");
            return;
        }
        StringBuilder text = new StringBuilder();
        for (PrescriptionItem i : p.getItems()) {
            text.append(i).append(", ").append(i.getDosage()).append(", ").append(i.getFrequency())
                    .append(", ").append(i.getDurationDays()).append(" days ").append(i.getInstructions())
                    .append(i.isDispensed() ? " [given]" : "").append('\n');
        }
        List<String> problems = pharmacy.validateStockAndExpiry(p);
        if (!problems.isEmpty()) {
            text.append("\nStock warnings:\n").append(String.join("\n", problems));
        }
        detailsArea.setText(text.toString());
    }

    private void onDispense() throws HospitalException {
        Prescription p = selectedPrescription();
        if (p != null && Theme.confirm(getScene().getWindow(), "Dispense " + p.getId() + "?")) {
            pharmacy.dispense(p.getId(), auth.getCurrentWorker().getId());
            Theme.showInfo(getScene().getWindow(), "Medicines dispensed");
        }
    }

    private void onDispensePartial() throws HospitalException {
        Prescription p = selectedPrescription();
        if (p != null && Theme.confirm(getScene().getWindow(),
                "Dispense the available items of " + p.getId() + "?")) {
            pharmacy.dispensePartial(p.getId(), auth.getCurrentWorker().getId());
            Theme.showInfo(getScene().getWindow(), "Available medicines dispensed");
        }
    }

    private void onAddMedicine() throws HospitalException {
        inv.addMedicine(readForm("NEW"));
        Theme.showInfo(getScene().getWindow(), "Medicine added");
    }

    private void onUpdateMedicine() throws HospitalException {
        Medicine selected = selectedMedicine();
        if (selected != null) {
            inv.updateMedicine(readForm(selected.getId()));    // a new object, not the stored one
            Theme.showInfo(getScene().getWindow(), "Medicine updated");
        }
    }

    private void onRestock() throws HospitalException {
        Medicine selected = selectedMedicine();
        if (selected != null) {
            inv.restock(selected.getId(), Validator.parseInt(restockField.getText(), "Restock quantity"));
            restockField.clear();
            Theme.showInfo(getScene().getWindow(), "Stock updated");
        }
    }

    private Medicine readForm(String id) throws HospitalException {
        Medicine m = new Medicine(id, nameField.getText(), genericField.getText(),
                categoryField.getText(),
                Validator.parseDouble(priceField.getText(), "Price"),
                Validator.parseInt(quantityField.getText(), "Quantity"),
                Validator.parseInt(reorderField.getText(), "Reorder level"),
                Validator.parseDate(expiryField.getText(), "Expiry date"));
        if (!contraField.getText().isBlank()) {
            m.setContraindications(List.of(contraField.getText().split(";")));
        }
        return m;
    }

    private void fillForm(Medicine m) {
        if (m == null) {
            return;
        }
        nameField.setText(m.getName());
        genericField.setText(m.getGenericName());
        categoryField.setText(m.getCategory());
        priceField.setText(String.valueOf(m.getPrice()));
        quantityField.setText(String.valueOf(m.getQuantity()));
        reorderField.setText(String.valueOf(m.getReorderLevel()));
        expiryField.setText(m.getExpiryDate().toString());
        contraField.setText(String.join(";", m.getContraindications()));
    }

    private Prescription selectedPrescription() {
        Prescription p = prescriptionTable.getSelectionModel().getSelectedItem();
        if (p == null) {
            Theme.showWarning(getScene().getWindow(), "Select a prescription first");
        }
        return p;
    }

    private Medicine selectedMedicine() {
        Medicine m = inventoryTable.getSelectionModel().getSelectedItem();
        if (m == null) {
            Theme.showWarning(getScene().getWindow(), "Select a medicine first");
        }
        return m;
    }

    // Every button shows the error message if it fails, then reloads the tables
    private Button button(String text, Action action) {
        Button b = new Button(text);
        Theme.styleButton(b);
        b.setOnAction(e -> {
            try {
                action.run();
                refresh();
            } catch (HospitalException ex) {
                Theme.showError(getScene().getWindow(), ex.getMessage());
            }
        });
        return b;
    }

    private static TextField field(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        return f;
    }
}
