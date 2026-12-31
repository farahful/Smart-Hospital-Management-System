package gui.people;

import gui.core.MainFrame;
import gui.core.Theme;
import gui.core.Refreshable;
import model.people.Patient;
import service.people.PatientService;
import util.Validator;

import java.time.LocalDate;
import java.util.Arrays;

import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.geometry.Insets;

public class PatientPanel extends BorderPane implements Refreshable {

    private MainFrame frame;
    private PatientService ps;

    private TableView<Patient> patientTable;

    private TextField searchField;
    private TextField nameField;
    private TextField ageField;
    private TextField phoneField;
    private TextField emailField;
    private TextField emergencyField;
    private TextField insuranceField;
    private TextField allergiesField;

    private ComboBox<String> genderCombo;
    private ComboBox<String> bloodTypeCombo;

    private Button addButton;
    private Button updateButton;
    private Button deleteButton;
    private Button clearButton;

    public PatientPanel(MainFrame frame, PatientService ps) {
        this.frame = frame;
        this.ps = ps;

        initUI();
        refresh();
    }

    private void initUI() {

        setPadding(new Insets(20));

        HBox title = Theme.createHeader("Patient Management");

        searchField = new TextField();
        searchField.setPromptText("Search by ID, name or phone");
        Theme.styleField(searchField);
        searchField.setOnAction(e -> onSearch());

        Button searchButton = new Button("Search");
        Theme.styleButton(searchButton);
        searchButton.setOnAction(e -> onSearch());

        Button showAllButton = new Button("Show All");
        Theme.styleButton(showAllButton);
        showAllButton.setOnAction(e -> refresh());

        HBox searchBox = new HBox(10, searchField, searchButton, showAllButton);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        VBox top = new VBox(15, title, searchBox);

        patientTable = new TableView<>();

        TableColumn<Patient, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Patient, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));

        TableColumn<Patient, Integer> ageCol = new TableColumn<>("Age");
        ageCol.setCellValueFactory(new PropertyValueFactory<>("age"));

        TableColumn<Patient, String> genderCol = new TableColumn<>("Gender");
        genderCol.setCellValueFactory(new PropertyValueFactory<>("gender"));

        TableColumn<Patient, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));

        TableColumn<Patient, String> bloodCol = new TableColumn<>("Blood Type");
        bloodCol.setCellValueFactory(new PropertyValueFactory<>("bloodType"));

        TableColumn<Patient, LocalDate> dateCol = new TableColumn<>("Registered");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("registrationDate"));

        patientTable.getColumns().addAll(
                idCol, nameCol, ageCol, genderCol, phoneCol, bloodCol, dateCol
        );

        patientTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        Theme.styleTable(patientTable);

        patientTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldPatient, newPatient) -> onRowSelected()
        );

        nameField = new TextField();
        ageField = new TextField();
        phoneField = new TextField();
        emailField = new TextField();
        emergencyField = new TextField();
        insuranceField = new TextField();
        allergiesField = new TextField();

        genderCombo = new ComboBox<>();
        genderCombo.getItems().addAll("Male", "Female");
        genderCombo.setPromptText("Select gender");

        bloodTypeCombo = new ComboBox<>();
        bloodTypeCombo.getItems().addAll(
                "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
        );
        bloodTypeCombo.setPromptText("Select blood type");

        nameField.setPromptText("Full name");
        ageField.setPromptText("Age");
        phoneField.setPromptText("Phone number");
        emailField.setPromptText("Email (optional)");
        emergencyField.setPromptText("Emergency contact");
        insuranceField.setPromptText("Insurance number (optional)");
        allergiesField.setPromptText("Allergies separated by ;");

        Theme.styleField(nameField);
        Theme.styleField(ageField);
        Theme.styleField(phoneField);
        Theme.styleField(emailField);
        Theme.styleField(emergencyField);
        Theme.styleField(insuranceField);
        Theme.styleField(allergiesField);
        Theme.styleField(genderCombo);
        Theme.styleField(bloodTypeCombo);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(15));

        form.add(new Label("Full Name"), 0, 0);
        form.add(nameField, 1, 0);
        form.add(new Label("Age"), 2, 0);
        form.add(ageField, 3, 0);

        form.add(new Label("Gender"), 0, 1);
        form.add(genderCombo, 1, 1);
        form.add(new Label("Blood Type"), 2, 1);
        form.add(bloodTypeCombo, 3, 1);

        form.add(new Label("Phone"), 0, 2);
        form.add(phoneField, 1, 2);
        form.add(new Label("Email"), 2, 2);
        form.add(emailField, 3, 2);

        form.add(new Label("Emergency Contact"), 0, 3);
        form.add(emergencyField, 1, 3);
        form.add(new Label("Insurance No."), 2, 3);
        form.add(insuranceField, 3, 3);

        form.add(new Label("Allergies"), 0, 4);
        form.add(allergiesField, 1, 4, 3, 1);

        addButton = new Button("Register");
        updateButton = new Button("Update");
        deleteButton = new Button("Delete");
        clearButton = new Button("Clear");

        Theme.styleButton(addButton);
        Theme.styleButton(updateButton);
        Theme.styleDangerButton(deleteButton);
        Theme.styleButton(clearButton);

        addButton.setOnAction(e -> onRegister());
        updateButton.setOnAction(e -> onUpdate());
        deleteButton.setOnAction(e -> onDelete());
        clearButton.setOnAction(e -> clearForm());

        HBox buttons = new HBox(10, addButton, updateButton, deleteButton, clearButton);

        VBox bottom = new VBox(10, form, buttons);

        setTop(top);
        setCenter(patientTable);
        setBottom(bottom);
    }

    @Override
    public void refresh() {
        patientTable.setItems(
                FXCollections.observableArrayList(ps.getAll())
        );
        patientTable.refresh();
    }

    public void onSearch() {
        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            refresh();
            return;
        }

        patientTable.setItems(
                FXCollections.observableArrayList(ps.search(keyword))
        );
        patientTable.refresh();
    }

    public void onRowSelected() {
        Patient p = patientTable.getSelectionModel().getSelectedItem();

        if (p == null) {
            return;
        }

        nameField.setText(p.getFullName());
        ageField.setText(String.valueOf(p.getAge()));
        genderCombo.setValue(p.getGender());
        phoneField.setText(p.getPhone());
        emailField.setText(p.getEmail());
        bloodTypeCombo.setValue(p.getBloodType());
        emergencyField.setText(p.getEmergencyContact());
        insuranceField.setText(p.getInsuranceNo());
        allergiesField.setText(String.join(";", p.getAllergies()));
    }

    public Patient buildPatientFromForm() throws Exception {

        String name = nameField.getText().trim();
        int age = Validator.parseInt(ageField.getText(), "Age");

        Patient p = new Patient(
                ps.nextId(),
                name,
                age,
                genderCombo.getValue(),
                phoneField.getText().trim(),
                emailField.getText().trim(),
                bloodTypeCombo.getValue(),
                emergencyField.getText().trim(),
                insuranceField.getText().trim(),
                LocalDate.now()
        );

        String allergies = allergiesField.getText().trim();

        if (!allergies.isEmpty()) {
            for (String allergy : allergies.split(";")) {
                p.addAllergy(allergy.trim());
            }
        }

        return p;
    }

    public void onRegister() {
        try {
            Patient p = buildPatientFromForm();
            ps.registerPatient(p);

            Theme.showInfo(getScene().getWindow(),
                    "Patient registered successfully!");

            refresh();
            clearForm();

        } catch (Exception e) {
            Theme.showError(getScene().getWindow(), e.getMessage());
        }
    }

    public void onUpdate() {
        Patient selected = patientTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            Theme.showWarning(getScene().getWindow(),
                    "Please select a patient first.");
            return;
        }

        try {
            selected.setFullName(nameField.getText().trim());
            selected.setAge(Validator.parseInt(ageField.getText(), "Age"));
            selected.setGender(genderCombo.getValue());
            selected.setPhone(phoneField.getText().trim());
            selected.setEmail(emailField.getText().trim());
            selected.setBloodType(bloodTypeCombo.getValue());
            selected.setEmergencyContact(emergencyField.getText().trim());
            selected.setInsuranceNo(insuranceField.getText().trim());

            for (String allergy : selected.getAllergies().toArray(new String[0])) {
                selected.removeAllergy(allergy);
            }

            String allergies = allergiesField.getText().trim();

            if (!allergies.isEmpty()) {
                Arrays.stream(allergies.split(";"))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .forEach(selected::addAllergy);
            }

            ps.updatePatient(selected);

            Theme.showInfo(getScene().getWindow(),
                    "Patient updated successfully!");

            refresh();
            clearForm();

        } catch (Exception e) {
            Theme.showError(getScene().getWindow(), e.getMessage());
        }
    }

    public void onDelete() {
        Patient selected = patientTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            Theme.showWarning(getScene().getWindow(),
                    "Please select a patient first.");
            return;
        }

        boolean confirm = Theme.confirm(
                getScene().getWindow(),
                "Are you sure you want to delete this patient?"
        );

        if (!confirm) {
            return;
        }

        try {
            ps.deletePatient(selected.getId());

            Theme.showInfo(getScene().getWindow(),
                    "Patient deleted successfully!");

            refresh();
            clearForm();

        } catch (Exception e) {
            Theme.showError(getScene().getWindow(), e.getMessage());
        }
    }

    public void clearForm() {
        patientTable.getSelectionModel().clearSelection();

        nameField.clear();
        ageField.clear();
        phoneField.clear();
        emailField.clear();
        emergencyField.clear();
        insuranceField.clear();
        allergiesField.clear();

        genderCombo.setValue(null);
        bloodTypeCombo.setValue(null);
    }
}