package gui.people;

import gui.core.MainFrame;
import gui.core.Theme;
import gui.core.Refreshable;
import model.people.Department;
import model.staff.Doctor;
import service.people.DoctorService;
import service.people.DepartmentService;
import util.Validator;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import javafx.collections.FXCollections;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class DoctorDepartmentPanel extends BorderPane implements Refreshable {

    private MainFrame frame;
    private DoctorService doctorService;
    private DepartmentService departmentService;

    private TabPane tabs;

    private TableView<Doctor> doctorTable;
    private TableView<Department> deptTable;

    private TextField nameField;
    private TextField ageField;
    private TextField phoneField;
    private TextField emailField;
    private TextField usernameField;
    private PasswordField passwordField;
    private TextField salaryField;
    private TextField hireDateField;
    private TextField specializationField;
    private TextField feeField;
    private TextField availableDaysField;
    private TextField workStartField;
    private TextField workEndField;
    private TextField maxPatientsField;

    private ComboBox<String> genderCombo;
    private ComboBox<Department> deptCombo;

    private TextField deptNameField;
    private TextField locationField;

    private Button addDoctorButton;
    private Button updateDoctorButton;
    private Button deactivateDoctorButton;
    private Button activateDoctorButton;
    private Button assignDoctorButton;

    private Button addDeptButton;
    private Button updateDeptButton;
    private Button deleteDeptButton;

    public DoctorDepartmentPanel(MainFrame frame,
                                 DoctorService dos,
                                 DepartmentService des) {

        this.frame = frame;
        this.doctorService = dos;
        this.departmentService = des;

        initUI();
        refresh();
    }

    private void initUI() {

        setPadding(new Insets(20));

        HBox title = Theme.createHeader("Doctors and Departments");

        tabs = new TabPane();

        Tab doctorTab = new Tab("Doctors");
        Tab departmentTab = new Tab("Departments");

        doctorTab.setClosable(false);
        departmentTab.setClosable(false);

        doctorTab.setContent(createDoctorTab());
        departmentTab.setContent(createDepartmentTab());

        tabs.getTabs().addAll(doctorTab, departmentTab);

        setTop(title);
        setCenter(tabs);
    }

    private VBox createDoctorTab() {

        doctorTable = new TableView<>();

        TableColumn<Doctor, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getId()));

        TableColumn<Doctor, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getFullName()));

        TableColumn<Doctor, String> specializationCol =
                new TableColumn<>("Specialization");
        specializationCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getSpecialization()));

        TableColumn<Doctor, String> departmentCol =
                new TableColumn<>("Department");
        departmentCol.setCellValueFactory(data -> {
            Department d = departmentService.findById(
                    data.getValue().getDepartmentId());

            return new ReadOnlyStringWrapper(
                    d == null ? "" : d.getName());
        });

        TableColumn<Doctor, String> feeCol = new TableColumn<>("Fee");
        feeCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        String.format("%.2f", data.getValue().getConsultationFee())));

        TableColumn<Doctor, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().isActive() ? "Active" : "Inactive"));

        doctorTable.getColumns().addAll(
                idCol, nameCol, specializationCol,
                departmentCol, feeCol, statusCol
        );

        doctorTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        Theme.styleTable(doctorTable);

        doctorTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldDoctor, newDoctor) -> onDoctorSelected());

        nameField = new TextField();
        ageField = new TextField();
        phoneField = new TextField();
        emailField = new TextField();
        usernameField = new TextField();
        passwordField = new PasswordField();
        salaryField = new TextField();
        hireDateField = new TextField();
        specializationField = new TextField();
        feeField = new TextField();
        availableDaysField = new TextField();
        workStartField = new TextField();
        workEndField = new TextField();
        maxPatientsField = new TextField();

        genderCombo = new ComboBox<>();
        genderCombo.getItems().addAll("Male", "Female");
        genderCombo.setPromptText("Gender");

        deptCombo = new ComboBox<>();
        deptCombo.setPromptText("Department");

        nameField.setPromptText("Full name");
        ageField.setPromptText("Age");
        phoneField.setPromptText("Phone");
        emailField.setPromptText("Email");
        usernameField.setPromptText("Username");
        passwordField.setPromptText("Password");
        salaryField.setPromptText("Salary");
        hireDateField.setPromptText("Hire date (yyyy-MM-dd)");
        specializationField.setPromptText("Specialization");
        feeField.setPromptText("Consultation fee");
        availableDaysField.setPromptText("MONDAY|TUESDAY");
        workStartField.setPromptText("Work start (HH:mm)");
        workEndField.setPromptText("Work end (HH:mm)");
        maxPatientsField.setPromptText("Max patients per day");

        Theme.styleField(nameField);
        Theme.styleField(ageField);
        Theme.styleField(phoneField);
        Theme.styleField(emailField);
        Theme.styleField(usernameField);
        Theme.styleField(passwordField);
        Theme.styleField(salaryField);
        Theme.styleField(hireDateField);
        Theme.styleField(specializationField);
        Theme.styleField(feeField);
        Theme.styleField(availableDaysField);
        Theme.styleField(workStartField);
        Theme.styleField(workEndField);
        Theme.styleField(maxPatientsField);
        Theme.styleField(genderCombo);
        Theme.styleField(deptCombo);
        

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(15));

        form.add(new Label("Name"), 0, 0);
        form.add(nameField, 1, 0);
        form.add(new Label("Age"), 2, 0);
        form.add(ageField, 3, 0);

        form.add(new Label("Gender"), 0, 1);
        form.add(genderCombo, 1, 1);
        form.add(new Label("Phone"), 2, 1);
        form.add(phoneField, 3, 1);

        form.add(new Label("Email"), 0, 2);
        form.add(emailField, 1, 2);
        form.add(new Label("Username"), 2, 2);
        form.add(usernameField, 3, 2);

        form.add(new Label("Password"), 0, 3);
        form.add(passwordField, 1, 3);
        form.add(new Label("Salary"), 2, 3);
        form.add(salaryField, 3, 3);

        form.add(new Label("Hire Date"), 0, 4);
        form.add(hireDateField, 1, 4);
        form.add(new Label("Specialization"), 2, 4);
        form.add(specializationField, 3, 4);

        form.add(new Label("Department"), 0, 5);
        form.add(deptCombo, 1, 5);
        form.add(new Label("Consultation Fee"), 2, 5);
        form.add(feeField, 3, 5);

        form.add(new Label("Available Days"), 0, 6);
        form.add(availableDaysField, 1, 6);
        form.add(new Label("Work Start"), 2, 6);
        form.add(workStartField, 3, 6);

        form.add(new Label("Work End"), 0, 7);
        form.add(workEndField, 1, 7);
        form.add(new Label("Max Patients"), 2, 7);
        form.add(maxPatientsField, 3, 7);

        addDoctorButton = new Button("Add Doctor");
        updateDoctorButton = new Button("Update Doctor");
        deactivateDoctorButton = new Button("Deactivate Doctor");
        assignDoctorButton = new Button("Assign Department");
        activateDoctorButton = new Button("Activate Doctor");

        Theme.styleButton(addDoctorButton);
        Theme.styleButton(updateDoctorButton);
        Theme.styleDangerButton(deactivateDoctorButton);
        Theme.styleButton(assignDoctorButton);
        Theme.styleButton(activateDoctorButton);

        addDoctorButton.setOnAction(e -> onAddDoctor());
        updateDoctorButton.setOnAction(e -> onUpdateDoctor());
        deactivateDoctorButton.setOnAction(e -> onDeactivateDoctor());
        assignDoctorButton.setOnAction(e -> onAssignDoctor());
        activateDoctorButton.setOnAction(e -> onActivateDoctor());

        HBox buttons = new HBox(10,
            addDoctorButton,
            updateDoctorButton,
            deactivateDoctorButton,
            activateDoctorButton,
            assignDoctorButton
        );

        return new VBox(10, doctorTable, form, buttons);
    }
    public void onActivateDoctor() {

        Doctor d = doctorTable.getSelectionModel().getSelectedItem();

        if (d == null) {
            Theme.showWarning(getScene().getWindow(),
                    "Please select a doctor first.");
            return;
        }

        if (!Theme.confirm(getScene().getWindow(),
                "Are you sure you want to activate this doctor?")) {
            return;
        }

        try {
            doctorService.activateDoctor(d.getId());

            Theme.showInfo(getScene().getWindow(),
                    "Doctor activated successfully!");

            refresh();
            clearDoctorForm();

        } catch (Exception e) {
            Theme.showError(getScene().getWindow(), e.getMessage());
        }
    }

    private VBox createDepartmentTab() {

        deptTable = new TableView<>();

        TableColumn<Department, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getId()));

        TableColumn<Department, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getName()));

        TableColumn<Department, String> locationCol =
                new TableColumn<>("Location");
        locationCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getLocation()));

        TableColumn<Department, String> headDoctorCol =
                new TableColumn<>("Head Doctor");
        headDoctorCol.setCellValueFactory(data -> {
            Doctor d = doctorService.findDoctor(
                    data.getValue().getHeadDoctorId());

            return new ReadOnlyStringWrapper(
                    d == null ? "" : d.getFullName());
        });

        TableColumn<Department, String> doctorsCol =
                new TableColumn<>("Doctors");
        doctorsCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        String.valueOf(
                                departmentService.getDoctorCount(
                                        data.getValue().getId()))));

        deptTable.getColumns().addAll(
                idCol, nameCol, locationCol, headDoctorCol, doctorsCol
        );

        deptTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        Theme.styleTable(deptTable);

        deptTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldDept, newDept) -> onDepartmentSelected());

        deptNameField = new TextField();
        locationField = new TextField();

        deptNameField.setPromptText("Department name");
        locationField.setPromptText("Location");

        Theme.styleField(deptNameField);
        Theme.styleField(locationField);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(15));

        form.add(new Label("Department Name"), 0, 0);
        form.add(deptNameField, 1, 0);
        form.add(new Label("Location"), 2, 0);
        form.add(locationField, 3, 0);

        addDeptButton = new Button("Add Department");
        updateDeptButton = new Button("Update Department");
        deleteDeptButton = new Button("Delete Department");

        Theme.styleButton(addDeptButton);
        Theme.styleButton(updateDeptButton);
        Theme.styleDangerButton(deleteDeptButton);

        addDeptButton.setOnAction(e -> onAddDepartment());
        updateDeptButton.setOnAction(e -> onUpdateDepartment());
        deleteDeptButton.setOnAction(e -> onDeleteDepartment());

        HBox buttons = new HBox(10,
                addDeptButton,
                updateDeptButton,
                deleteDeptButton
        );

        return new VBox(10, deptTable, form, buttons);
    }

    @Override
    public void refresh() {

        doctorTable.setItems(
                FXCollections.observableArrayList(
                        doctorService.getAllDoctors()));
        doctorTable.refresh();
        deptTable.setItems(
                FXCollections.observableArrayList(
                        departmentService.getAll()));
        deptTable.refresh();
        deptCombo.setItems(
                FXCollections.observableArrayList(
                        departmentService.getAll()));
        deptTable.refresh();
    }
        

    public void onDoctorSelected() {

        Doctor d = doctorTable.getSelectionModel().getSelectedItem();

        if (d == null) {
            return;
        }
        activateDoctorButton.setDisable(d.isActive());
        deactivateDoctorButton.setDisable(!d.isActive());
        nameField.setText(d.getFullName());
        ageField.setText(String.valueOf(d.getAge()));
        genderCombo.setValue(d.getGender());
        phoneField.setText(d.getPhone());
        emailField.setText(d.getEmail());
        usernameField.setText(d.getUsername());
        salaryField.setText(String.valueOf(d.getSalary()));
        hireDateField.setText(d.getHireDate().toString());
        specializationField.setText(d.getSpecialization());
        feeField.setText(String.valueOf(d.getConsultationFee()));
        availableDaysField.setText(
                String.join("|",
                        d.getAvailableDays().stream()
                                .map(DayOfWeek::name)
                                .toArray(String[]::new)));
        workStartField.setText(d.getWorkStart().toString());
        workEndField.setText(d.getWorkEnd().toString());
        maxPatientsField.setText(
                String.valueOf(d.getMaxPatientsPerDay()));

        for (Department dept : deptCombo.getItems()) {
            if (dept.getId().equals(d.getDepartmentId())) {
                deptCombo.setValue(dept);
                break;
            }
        }

        usernameField.setDisable(true);
        passwordField.setDisable(true);
    }

    public void onDepartmentSelected() {

        Department d = deptTable.getSelectionModel().getSelectedItem();

        if (d == null) {
            return;
        }

        deptNameField.setText(d.getName());
        locationField.setText(d.getLocation());
    }

    public void onAddDoctor() {

        try {
            Department dept = deptCombo.getValue();

            if (dept == null) {
                throw new IllegalArgumentException(
                        "Please select a department");
            }

            Set<DayOfWeek> days = new HashSet<>();

            for (String day : availableDaysField.getText().trim().split("\\|")) {
                days.add(DayOfWeek.valueOf(day.trim().toUpperCase()));
            }

            Map<String, String> data = new HashMap<>();

            data.put("fullName", nameField.getText().trim());
            data.put("age", String.valueOf(
                    Validator.parseInt(ageField.getText(), "Age")));
            data.put("gender", genderCombo.getValue());
            data.put("phone", phoneField.getText().trim());
            data.put("email", emailField.getText().trim());
            data.put("username", usernameField.getText().trim());
            data.put("password", passwordField.getText());
            data.put("salary", String.valueOf(
                    Validator.parseDouble(salaryField.getText(), "Salary")));
            data.put("hireDate", hireDateField.getText().trim());
            data.put("specialization", specializationField.getText().trim());
            data.put("departmentId", dept.getId());
            data.put("consultationFee", String.valueOf(
                    Validator.parseDouble(feeField.getText(), "Consultation fee")));
            data.put("availableDays", String.join("|",
                    days.stream().map(DayOfWeek::name).toArray(String[]::new)));
            data.put("workStart", workStartField.getText().trim());
            data.put("workEnd", workEndField.getText().trim());
            data.put("maxPatientsPerDay", String.valueOf(
                    Validator.parseInt(maxPatientsField.getText(),
                            "Max patients per day")));

            doctorService.addDoctor(data);

            Theme.showInfo(getScene().getWindow(),
                    "Doctor added successfully!");

            refresh();
            clearDoctorForm();

        } catch (Exception e) {
            Theme.showError(getScene().getWindow(), e.getMessage());
        }
    }

    public void onUpdateDoctor() {

        Doctor d = doctorTable.getSelectionModel().getSelectedItem();

        if (d == null) {
            Theme.showWarning(getScene().getWindow(),
                    "Please select a doctor first.");
            return;
        }

        try {
            Department dept = deptCombo.getValue();

            if (dept == null) {
                throw new IllegalArgumentException(
                        "Please select a department");
            }

            Set<DayOfWeek> days = new HashSet<>();

            for (String day : availableDaysField.getText().trim().split("\\|")) {
                days.add(DayOfWeek.valueOf(day.trim().toUpperCase()));
            }

            d.setFullName(nameField.getText().trim());
            d.setAge(Validator.parseInt(ageField.getText(), "Age"));
            d.setGender(genderCombo.getValue());
            d.setPhone(phoneField.getText().trim());
            d.setEmail(emailField.getText().trim());
            d.setSalary(Validator.parseDouble(salaryField.getText(), "Salary"));
            d.setSpecialization(specializationField.getText().trim());
            d.setDepartmentId(dept.getId());
            d.setConsultationFee(
                    Validator.parseDouble(feeField.getText(), "Consultation fee"));
            d.setAvailableDays(days);
            d.setWorkStart(Validator.parseTime(
                    workStartField.getText(), "Work start"));
            d.setWorkEnd(Validator.parseTime(
                    workEndField.getText(), "Work end"));
            d.setMaxPatientsPerDay(
                    Validator.parseInt(maxPatientsField.getText(),
                            "Max patients per day"));

            doctorService.updateDoctor(d);

            Theme.showInfo(getScene().getWindow(),
                    "Doctor updated successfully!");

            refresh();
            clearDoctorForm();

        } catch (Exception e) {
            Theme.showError(getScene().getWindow(), e.getMessage());
        }
    }

    public void onDeactivateDoctor() {

        Doctor d = doctorTable.getSelectionModel().getSelectedItem();

        if (d == null) {
            Theme.showWarning(getScene().getWindow(),
                    "Please select a doctor first.");
            return;
        }

        if (!Theme.confirm(getScene().getWindow(),
                "Are you sure you want to deactivate this doctor?")) {
            return;
        }

        try {
            doctorService.deactivateDoctor(d.getId());

            Theme.showInfo(getScene().getWindow(),
                    "Doctor deactivated successfully!");

            refresh();
            clearDoctorForm();

        } catch (Exception e) {
            Theme.showError(getScene().getWindow(), e.getMessage());
        }
    }

    public void onAddDepartment() {

        try {
            departmentService.addDepartment(
                    deptNameField.getText().trim(),
                    locationField.getText().trim());

            Theme.showInfo(getScene().getWindow(),
                    "Department added successfully!");

            refresh();
            clearDepartmentForm();

        } catch (Exception e) {
            Theme.showError(getScene().getWindow(), e.getMessage());
        }
    }

    public void onUpdateDepartment() {

        Department d = deptTable.getSelectionModel().getSelectedItem();

        if (d == null) {
            Theme.showWarning(getScene().getWindow(),
                    "Please select a department first.");
            return;
        }

        try {
            d.setName(deptNameField.getText().trim());
            d.setLocation(locationField.getText().trim());

            departmentService.updateDepartment(d);

            Theme.showInfo(getScene().getWindow(),
                    "Department updated successfully!");

            refresh();
            clearDepartmentForm();

        } catch (Exception e) {
            Theme.showError(getScene().getWindow(), e.getMessage());
        }
    }

    public void onDeleteDepartment() {

        Department d = deptTable.getSelectionModel().getSelectedItem();

        if (d == null) {
            Theme.showWarning(getScene().getWindow(),
                    "Please select a department first.");
            return;
        }

        if (!Theme.confirm(getScene().getWindow(),
                "Are you sure you want to delete this department?")) {
            return;
        }

        try {
            departmentService.deleteDepartment(d.getId());

            Theme.showInfo(getScene().getWindow(),
                    "Department deleted successfully!");

            refresh();
            clearDepartmentForm();

        } catch (Exception e) {
            Theme.showError(getScene().getWindow(), e.getMessage());
        }
    }

    public void onAssignDoctor() {

        Doctor d = doctorTable.getSelectionModel().getSelectedItem();
        Department dept = deptCombo.getValue();

        if (d == null || dept == null) {
            Theme.showWarning(getScene().getWindow(),
                    "Please select a doctor and a department.");
            return;
        }

        try {
            departmentService.assignDoctor(dept.getId(), d.getId());

            Theme.showInfo(getScene().getWindow(),
                    "Doctor assigned successfully!");

            refresh();

        } catch (Exception e) {
            Theme.showError(getScene().getWindow(), e.getMessage());
        }
    }

    public void clearDoctorForm() {

        doctorTable.getSelectionModel().clearSelection();

        nameField.clear();
        ageField.clear();
        phoneField.clear();
        emailField.clear();
        usernameField.clear();
        passwordField.clear();
        salaryField.clear();
        hireDateField.clear();
        specializationField.clear();
        feeField.clear();
        availableDaysField.clear();
        workStartField.clear();
        workEndField.clear();
        maxPatientsField.clear();

        genderCombo.setValue(null);
        deptCombo.setValue(null);
        activateDoctorButton.setDisable(true);
        deactivateDoctorButton.setDisable(true);

        usernameField.setDisable(false);
        passwordField.setDisable(false);
    }

    public void clearDepartmentForm() {

        deptTable.getSelectionModel().clearSelection();
        deptNameField.clear();
        locationField.clear();
    }
}