/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hospitalsystem;


import java.time.*;
import java.util.*;
import java.util.function.Function;
import exception.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.*;
import model.Priority;
import service.*;
import util.Validator;

public class CheckInPanel extends BorderPane implements Refreshable {
    private final CheckInService cs;
    private final AppointmentService as;
    private final PatientService ps;
    private final DoctorService ds;
    private final TextField searchField = new TextField();
    private final TableView<Appointment> todayTable = new TableView<>();
    private final ComboBox<Priority> priorityCombo = new ComboBox<>();
    private final ComboBox<Patient> walkInPatientCombo = new ComboBox<>();
    private final ComboBox<Doctor> walkInDoctorCombo = new ComboBox<>();
    private final Button checkInButton = new Button("Check in");
    private final Button walkInButton = new Button("Walk-in");
    private List<Appointment> today = new ArrayList<>();

    public CheckInPanel(MainFrame frame, CheckInService cs, AppointmentService as, PatientService ps,
            DoctorService ds) {
        this.cs = cs;
        this.as = as;
        this.ps = ps;
        this.ds = ds;
        initUI();
    }

    private void initUI() {
        setTop(Theme.createHeader("Check-In"));
        setBackground(new Background(new BackgroundFill(Theme.BACKGROUND, CornerRadii.EMPTY, Insets.EMPTY)));
        searchField.setPromptText("Patient ID or name");
        searchField.textProperty().addListener((o, a, b) -> onSearch());

        todayTable.getColumns().addAll(col("Appointment ID", Appointment::getId),
                col("Patient", a -> ps.findById(a.getPatientId()).getFullName()),
                col("Doctor", a -> ds.findDoctor(a.getDoctorId()).getFullName()),
                col("Time", a -> a.getTime().toString()), col("Status", a -> a.getStatus().toString()));
        Theme.styleTable(todayTable);

        priorityCombo.setItems(FXCollections.observableArrayList(Priority.values()));
        priorityCombo.setValue(Priority.NORMAL);
        Label priorityLabel = new Label("Priority");
        priorityLabel.setFont(Theme.LABEL_FONT);
        for (Node n : new Node[] { searchField, priorityCombo, walkInPatientCombo, walkInDoctorCombo }) {
            Theme.styleField(n);
        }
        walkInPatientCombo.setPromptText("Patient");
        walkInDoctorCombo.setPromptText("Doctor");
        Theme.styleButton(checkInButton);
        Theme.styleButton(walkInButton);

        VBox box = new VBox(10, searchField, todayTable,
                new HBox(10, priorityLabel, priorityCombo, checkInButton),
                new HBox(10, walkInPatientCombo, walkInDoctorCombo, walkInButton));
        box.setPadding(new Insets(20));
        box.setBackground(new Background(new BackgroundFill(Theme.SURFACE, CornerRadii.EMPTY, Insets.EMPTY)));
        BorderPane.setMargin(box, new Insets(20));
        setCenter(box);

        checkInButton.setOnAction(e -> onCheckIn());
        walkInButton.setOnAction(e -> onWalkIn());
    }

    @Override
    public void refresh() {
        today = as.getByDate(LocalDate.now());
        onSearch();
        walkInPatientCombo.setItems(FXCollections.observableArrayList(ps.getAll()));
        walkInDoctorCombo.setItems(
                FXCollections.observableArrayList(ds.getAvailableDoctors(LocalDate.now(), LocalTime.now())));
    }

    private void onSearch() {
        String k = searchField.getText().trim().toLowerCase();
        List<Appointment> shown = new ArrayList<>();
        for (Appointment a : today) {
            if (a.getPatientId().toLowerCase().contains(k)
                    || ps.findById(a.getPatientId()).getFullName().toLowerCase().contains(k)) {
                shown.add(a);
            }
        }
        todayTable.setItems(FXCollections.observableArrayList(shown));
    }

    private void onCheckIn() {
        try {
            Validator.validateSelection(todayTable.getSelectionModel().getSelectedIndex());
            QueueTicket t = cs.checkIn(todayTable.getSelectionModel().getSelectedItem().getId());
            if (priorityCombo.getValue() != Priority.NORMAL) {
                cs.setPriority(t.getTicketNo(), priorityCombo.getValue());
            }
            showTicket(t);
            refresh();
        } catch (HospitalException e) {
            error(e);
        }
    }

    private void onWalkIn() {
        try {
            if (walkInPatientCombo.getValue() == null || walkInDoctorCombo.getValue() == null) {
                throw new ValidationException("Select a patient and a doctor");
            }
            showTicket(cs.walkIn(walkInPatientCombo.getValue().getId(), walkInDoctorCombo.getValue().getId(),
                    priorityCombo.getValue()));
            refresh();
        } catch (HospitalException e) {
            error(e);
        }
    }

    private void showTicket(QueueTicket t) {
        Label big = new Label(t.getTicketNo());
        big.setFont(Theme.TITLE_FONT);
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText("Ticket number");
        a.getDialogPane().setContent(big);
        a.showAndWait();
    }

    private TableColumn<Appointment, String> col(String title, Function<Appointment, String> f) {
        TableColumn<Appointment, String> c = new TableColumn<>(title);
        c.setCellValueFactory(x -> new SimpleStringProperty(f.apply(x.getValue())));
        return c;
    }

    private void error(Exception e) {
        Theme.showError(getScene().getWindow(), e.getMessage());
    }
}
