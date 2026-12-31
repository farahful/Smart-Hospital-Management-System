
package gui.people;

import gui.core.*;
import model.staff.*;
import service.people.WorkerService;
import util.Validator;
import exception.ValidationException;

import java.time.LocalDate;
import java.util.*;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

public class WorkerPanel extends BorderPane implements Refreshable {

    private MainFrame frame;
    private WorkerService ws;

    private TableView<Worker> workerTable;

    private TextField searchField;
    private TextField nameField;
    private TextField ageField;
    private TextField phoneField;
    private TextField emailField;
    private TextField usernameField;
    private TextField salaryField;
    private TextField extraField;

    private PasswordField passwordField;

    private ComboBox<Role> roleCombo;
    private ComboBox<String> genderCombo;
    private DatePicker hireDatePicker;

    private Label extraLabel;

    private Button addButton;
    private Button updateButton;
    private Button deleteButton;
    private Button clearButton;

    public WorkerPanel(MainFrame frame, WorkerService ws) {
        this.frame = frame;
        this.ws = ws;

        initUI();
        refresh();
    }

    private void initUI() {

        setPadding(new Insets(20));
        setStyle("-fx-background-color: #F8F6FC;");

        VBox main = new VBox(15);

        HBox header = Theme.createHeader("Manage Workers");

        searchField = new TextField();
        searchField.setPromptText("Search by ID, name or username");
        Theme.styleField(searchField);
        searchField.setOnAction(e -> onSearch());

        Button searchButton = new Button("Search");
        Theme.styleButton(searchButton);
        searchButton.setOnAction(e -> onSearch());

        HBox searchBox = new HBox(10, searchField, searchButton);

        workerTable = new TableView<>();

        TableColumn<Worker, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(data.getValue().getId()));

        TableColumn<Worker, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(data.getValue().getFullName()));

        TableColumn<Worker, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(data.getValue().getRole().getLabel()));

        TableColumn<Worker, String> usernameCol = new TableColumn<>("Username");
        usernameCol.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(data.getValue().getUsername()));

        TableColumn<Worker, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(data.getValue().getPhone()));

        TableColumn<Worker, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                data.getValue().isActive() ? "Active" : "Inactive"
            ));

        workerTable.getColumns().addAll(
            idCol, nameCol, roleCol, usernameCol, phoneCol, statusCol
        );

        Theme.styleTable(workerTable);
        workerTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        workerTable.getSelectionModel().selectedItemProperty()
            .addListener((obs, oldValue, newValue) -> onRowSelected());

        nameField = new TextField();
        ageField = new TextField();
        phoneField = new TextField();
        emailField = new TextField();
        usernameField = new TextField();
        salaryField = new TextField();
        passwordField = new PasswordField();

        genderCombo = new ComboBox<>();
        genderCombo.setItems(
            FXCollections.observableArrayList("Male", "Female")
        );
        genderCombo.setPromptText("Select gender");

        hireDatePicker = new DatePicker(LocalDate.now());
        hireDatePicker.setPromptText("Hire date");

        roleCombo = new ComboBox<>();
        roleCombo.setItems(FXCollections.observableArrayList(
            Role.ADMIN,
            Role.RECEPTIONIST,
            Role.PHARMACIST,
            Role.ACCOUNTANT
        ));

        roleCombo.setConverter(new StringConverter<Role>() {
            @Override
            public String toString(Role role) {
                return role == null ? "" : role.getLabel();
            }

            @Override
            public Role fromString(String string) {
                return Role.fromString(string);
            }
        });

        roleCombo.setPromptText("Select role");

        roleCombo.setOnAction(e -> updateExtraField());

        nameField.setPromptText("Full name");
        ageField.setPromptText("Age");
        phoneField.setPromptText("Phone");
        emailField.setPromptText("Email");
        usernameField.setPromptText("Username");
        passwordField.setPromptText("Password");
        salaryField.setPromptText("Salary");

        Theme.styleField(nameField);
        Theme.styleField(ageField);
        Theme.styleField(phoneField);
        Theme.styleField(emailField);
        Theme.styleField(usernameField);
        Theme.styleField(passwordField);
        Theme.styleField(salaryField);
        Theme.styleField(genderCombo);
        Theme.styleField(roleCombo);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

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
        form.add(hireDatePicker, 1, 4);

        form.add(new Label("Role"), 2, 4);
        form.add(roleCombo, 3, 4);

        extraLabel = new Label();
        extraField = new TextField();

        extraField.setPromptText("Enter required information");
        Theme.styleField(extraField);

        addButton = new Button("Add");
        updateButton = new Button("Update");
        deleteButton = new Button("Delete");
        clearButton = new Button("Clear");

        Theme.styleButton(addButton);
        Theme.styleButton(updateButton);
        Theme.styleDangerButton(deleteButton);
        Theme.styleButton(clearButton);

        addButton.setOnAction(e -> onAdd());
        updateButton.setOnAction(e -> onUpdate());
        deleteButton.setOnAction(e -> onDelete());
        clearButton.setOnAction(e -> clearForm());

        HBox buttons = new HBox(10,
            addButton, updateButton, deleteButton, clearButton
        );

        main.getChildren().addAll(
            header, searchBox, workerTable, form, buttons
        );

        VBox.setVgrow(workerTable, Priority.ALWAYS);

        setCenter(main);

        updateExtraField();
    }

    private void updateExtraField() {

        Role role = roleCombo.getValue();

        extraLabel.setText("");
        extraField.clear();

        GridPane form = (GridPane) nameField.getParent();

        form.getChildren().removeAll(extraLabel, extraField);

        if (role == Role.RECEPTIONIST) {
            extraLabel.setText("Desk Number");
            extraField.setPromptText("Enter desk number");
        }
        else if (role == Role.PHARMACIST) {
            extraLabel.setText("License Number");
            extraField.setPromptText("Enter license number");
        }
        else {
            return;
        }

        form.add(extraLabel, 0, 5);
        form.add(extraField, 1, 5);
    }

    @Override
    public void refresh() {

        ObservableList<Worker> workers =
            FXCollections.observableArrayList(
                ws.getAll().stream()
                    .filter(w -> w.getRole() != Role.DOCTOR)
                    .toList()
                );

        workerTable.setItems(workers);
        workerTable.refresh();
    }

    public void onSearch() {

        String keyword = searchField.getText();

        if (keyword == null || keyword.trim().isEmpty()) {
            refresh();
            return;
        }

        workerTable.setItems(
            FXCollections.observableArrayList(
                ws.search(keyword).stream()
                    .filter(w -> w.getRole() != Role.DOCTOR)
                    .toList()
            )
        );

        workerTable.refresh();
    }

    public void onRowSelected() {

        Worker worker = workerTable.getSelectionModel().getSelectedItem();

        if (worker == null) {
            return;
        }

        nameField.setText(worker.getFullName());
        ageField.setText(String.valueOf(worker.getAge()));
        genderCombo.setValue(worker.getGender());
        phoneField.setText(worker.getPhone());
        emailField.setText(worker.getEmail());
        usernameField.setText(worker.getUsername());
        salaryField.setText(String.valueOf(worker.getSalary()));

        roleCombo.setValue(worker.getRole());
        hireDatePicker.setValue(worker.getHireDate());

        if (worker.getRole() == Role.RECEPTIONIST ||
            worker.getRole() == Role.PHARMACIST) {
            extraField.setText(worker.extraCsv());
        }

        usernameField.setDisable(true);
        roleCombo.setDisable(true);
        hireDatePicker.setDisable(true);
        extraField.setDisable(true);

        passwordField.clear();
    }

    public void onAdd() {

        try {

            Map<String, String> data = new HashMap<>();

            data.put("fullName", nameField.getText().trim());
            data.put("age", String.valueOf(
                Validator.parseInt(ageField.getText(), "Age")
            ));
            data.put("gender", genderCombo.getValue());
            data.put("phone", phoneField.getText().trim());
            data.put("email", emailField.getText().trim());
            data.put("username", usernameField.getText().trim());
            data.put("password", passwordField.getText());
            data.put("salary", String.valueOf(
                Validator.parseDouble(salaryField.getText(), "Salary")
            ));

            if (hireDatePicker.getValue() == null) {
                throw new ValidationException("Hire date is required");
            }

            data.put("hireDate", hireDatePicker.getValue().toString());

            if (roleCombo.getValue() == null) {
                throw new ValidationException("Please select a role");
            }

            if (roleCombo.getValue() == Role.RECEPTIONIST) {
                data.put("deskNumber", extraField.getText().trim());
            }
            else if (roleCombo.getValue() == Role.PHARMACIST) {
                data.put("licenseNo", extraField.getText().trim());
            }

            ws.addWorker(roleCombo.getValue(), data);

            Theme.showInfo(
                getScene().getWindow(),
                "Worker added successfully!"
            );

            refresh();
            clearForm();

        } catch (Exception e) {

            Theme.showError(
                getScene() == null ? null : getScene().getWindow(),
                e.getMessage()
            );
        }
    }

    public void onUpdate() {

        Worker worker = workerTable.getSelectionModel().getSelectedItem();

        if (worker == null) {
            Theme.showWarning(
                getScene().getWindow(),
                "Please select a worker"
            );
            return;
        }

        try {

            worker.setFullName(nameField.getText().trim());

            worker.setAge(
                Validator.parseInt(ageField.getText(), "Age")
            );

            worker.setGender(genderCombo.getValue());
            worker.setPhone(phoneField.getText().trim());
            worker.setEmail(emailField.getText().trim());

            worker.setSalary(
                Validator.parseDouble(salaryField.getText(), "Salary")
            );

            ws.updateWorker(worker);

            Theme.showInfo(
                getScene().getWindow(),
                "Worker updated successfully!"
            );

            refresh();
            clearForm();

        } catch (Exception e) {

            Theme.showError(
                getScene() == null ? null : getScene().getWindow(),
                e.getMessage()
            );
        }
    }

    public void onDelete() {

        Worker worker = workerTable.getSelectionModel().getSelectedItem();

        if (worker == null) {
            Theme.showWarning(
                getScene().getWindow(),
                "Please select a worker"
            );
            return;
        }

        boolean confirmed = Theme.confirm(
            getScene().getWindow(),
            "Are you sure you want to delete this worker?"
        );

        if (!confirmed) {
            return;
        }

        try {

            ws.deleteWorker(worker.getId());

            Theme.showInfo(
                getScene().getWindow(),
                "Worker deleted successfully!"
            );

            refresh();
            clearForm();

        } catch (Exception e) {

            Theme.showError(
                getScene() == null ? null : getScene().getWindow(),
                e.getMessage()
            );
        }
    }

    public void clearForm() {

        nameField.clear();
        ageField.clear();
        genderCombo.setValue(null);
        phoneField.clear();
        emailField.clear();
        usernameField.clear();
        passwordField.clear();
        salaryField.clear();
        extraField.clear();

        roleCombo.setValue(null);
        hireDatePicker.setValue(LocalDate.now());

        usernameField.setDisable(false);
        roleCombo.setDisable(false);
        hireDatePicker.setDisable(false);
        extraField.setDisable(false);

        workerTable.getSelectionModel().clearSelection();

        updateExtraField();
    }
}
