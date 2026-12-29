package gui.clinic;

import exception.HospitalException;
import exception.ValidationException;
import gui.core.MainFrame;
import gui.core.Refreshable;
import gui.core.Theme;
import model.clinic.Appointment;
import model.clinic.Consultation;
import model.people.Patient;
import service.clinic.PatientDirectory;
import util.Validator;

import java.util.*;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class DirectoryPanel extends BorderPane implements Refreshable {
    private final PatientDirectory directory;
    private final TextField searchField = new TextField();
    private final ComboBox<String> filterCombo = new ComboBox<>();
    private final TextField filterValueField = new TextField(); // "O+" or "20-40"
    private final ComboBox<String> sortCombo = new ComboBox<>();
    private final TableView<Patient> patientTable = new TableView<>();
    private final TextArea detailsArea = new TextArea();

    public DirectoryPanel(MainFrame frame, PatientDirectory directory) {
        this.directory = directory;
        initUI();
    }

    private void initUI() {
        setTop(Theme.createHeader("Patient Directory"));
        setBackground(new Background(new BackgroundFill(Theme.BACKGROUND, CornerRadii.EMPTY, Insets.EMPTY)));
        searchField.setPromptText("Name, ID or phone (press Enter)");
        filterCombo.setItems(FXCollections.observableArrayList("All", "Blood type", "Age range"));
        filterCombo.setValue("All");
        filterValueField.setPromptText("O+  or  20-40");
        sortCombo.setItems(FXCollections.observableArrayList("name", "age", "registrationDate"));
        sortCombo.setValue("name");
        detailsArea.setEditable(false);
        for (Node n : new Node[] { searchField, filterCombo, filterValueField, sortCombo, detailsArea }) {
            Theme.styleField(n);
        }

        patientTable.getColumns().addAll(col("ID", Patient::getId), col("Name", Patient::getFullName),
                col("Age", p -> "" + p.getAge()), col("Phone", Patient::getPhone),
                col("Blood Type", Patient::getBloodType), col("Last Visit", p -> {
                    List<Consultation> h = directory.getVisitHistory(p.getId());
                    return h.isEmpty() ? "-" : h.get(0).getStartTime().toLocalDate().toString();
                }));
        Theme.styleTable(patientTable);

        VBox box = new VBox(10, searchField, new HBox(10, filterCombo, filterValueField, sortCombo), patientTable,
                detailsArea);
        box.setPadding(new Insets(20));
        box.setBackground(new Background(new BackgroundFill(Theme.SURFACE, CornerRadii.EMPTY, Insets.EMPTY)));
        BorderPane.setMargin(box, new Insets(20));
        setCenter(box);

        searchField.setOnAction(e -> onSearch());
        filterCombo.setOnAction(e -> onFilter());
        filterValueField.setOnAction(e -> onFilter());
        sortCombo.setOnAction(e -> onSort());
        patientTable.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> onRowSelected());
    }

    @Override
    public void refresh() {
        show();
    }

    private void onSearch() {
        show();
    }

    private void onFilter() {
        show();
    }

    private void onSort() {
        show();
    }

    /** Search, then filter, then sort. */
    private void show() {
        try {
            String k = searchField.getText().trim();
            Set<Patient> found = new LinkedHashSet<>(directory.searchByName(k));
            if (!k.isEmpty()) {
                found.addAll(directory.searchById(k));
                found.addAll(directory.searchByPhone(k));
            }
            String v = filterValueField.getText().trim();
            if ("Blood type".equals(filterCombo.getValue())) {
                if (v.isEmpty()) {
                    throw new ValidationException("Type a blood type, for example A+");
                }
                Validator.validateBloodType(v.toUpperCase());
                found.retainAll(directory.filterByBloodType(v.toUpperCase()));
            
            } else if ("Age range".equals(filterCombo.getValue())) {
                String[] r = v.split("-");
                if (r.length != 2) {
                    throw new ValidationException("Age range looks like 20-40");
                }
                found.retainAll(directory.filterByAgeRange(Validator.parseInt(r[0].trim(), "Minimum age"),
                        Validator.parseInt(r[1].trim(), "Maximum age")));
            }
            patientTable.setItems(FXCollections.observableArrayList(
                    directory.sortBy(new ArrayList<>(found), sortCombo.getValue())));
        } catch (HospitalException | IllegalArgumentException e) {
             Theme.showError(getScene().getWindow(), e.getMessage());
            }
    }

    private void onRowSelected() {
        Patient p = patientTable.getSelectionModel().getSelectedItem();
        if (p == null) {
            return;
        }
        StringBuilder s = new StringBuilder("Allergies: " + p.getAllergies() + "\nChronic: "
                + p.getChronicDiseases() + "\n\nVisits:\n");
        for (Consultation c : directory.getVisitHistory(p.getId())) {
            s.append(c.getStartTime().toLocalDate()).append("  ").append(c.getDiagnosis()).append("\n");
        }
        s.append("\nAppointments:\n");
        for (Appointment a : directory.getAppointments(p.getId())) {
            s.append(a.getDate()).append(" ").append(a.getTime()).append("  ").append(a.getStatus()).append("\n");
        }
        detailsArea.setText(s.toString());
    }

    private TableColumn<Patient, String> col(String title, Function<Patient, String> f) {
        TableColumn<Patient, String> c = new TableColumn<>(title);
        c.setCellValueFactory(x -> new SimpleStringProperty(f.apply(x.getValue())));
        return c;
    }
}
