package gui.clinic;

import exception.HospitalException;
import exception.SchedulingConflictException;
import exception.ValidationException;
import gui.core.MainFrame;
import gui.core.Refreshable;
import gui.core.Theme;
import model.clinic.Appointment;
import model.clinic.AppointmentStatus;
import model.people.Patient;
import model.staff.Doctor;
import service.clinic.AppointmentService;
import service.people.DoctorService;
import service.people.PatientService;
import util.Validator;

import java.time.*;
import java.util.*;
import java.util.function.Function;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class AppointmentPanel extends BorderPane implements Refreshable {

    private final MainFrame frame;
    private final AppointmentService as;
    private final PatientService ps;
    private final DoctorService ds;
    private final TableView<Appointment> appointmentTable = new TableView<>();
    private final TableColumn<Appointment, AppointmentStatus> statusCol = new TableColumn<>("Status");
    private final ComboBox<Patient> patientCombo = new ComboBox<>();
    private final ComboBox<Doctor> doctorCombo = new ComboBox<>();
    private final ComboBox<LocalTime> slotCombo = new ComboBox<>();
    private final TextField dateField = new TextField(LocalDate.now().toString());
    private final TextField reasonField = new TextField();
    private final Button bookButton = new Button("Book");
    private final Button cancelButton = new Button("Cancel");
    private final Button rescheduleButton = new Button("Reschedule");
    private final Button noShowButton = new Button("No-show");

    public AppointmentPanel(MainFrame frame, AppointmentService as, PatientService ps, DoctorService ds) {
        this.frame = frame;
        this.as = as;
        this.ps = ps;
        this.ds = ds;
        initUI();
    }

    @Override
    public void refresh() {
        patientCombo.setItems(FXCollections.observableArrayList(ps.getAll()));
        doctorCombo.setItems(FXCollections.observableArrayList(ds.getAllDoctors()));
        loadTable();
        appointmentTable.getSelectionModel().clearSelection();
    }

    private void initUI() {
        setTop(Theme.createHeader("Appointments"));
        setBackground(new Background(new BackgroundFill(Theme.BACKGROUND, CornerRadii.EMPTY, Insets.EMPTY)));
        dateField.setPromptText("yyyy-MM-dd");
        reasonField.setPromptText("Reason");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Patient"), patientCombo, new Label("Doctor"), doctorCombo);
        form.addRow(1, new Label("Date"), dateField, new Label("Time"), slotCombo);
        form.addRow(2, new Label("Reason"), reasonField);
        for (Node n : form.getChildren()) {
            if (n instanceof Label l) {
                l.setFont(Theme.LABEL_FONT);
            } else {
                Theme.styleField(n);
            }
        }

        Theme.styleButton(bookButton);
        Theme.styleButton(rescheduleButton);
        Theme.styleDangerButton(cancelButton);
        Theme.styleDangerButton(noShowButton);

        statusCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getStatus()));

        appointmentTable.getColumns().addAll(
            col("ID", Appointment::getId),
            col("Patient", a -> {
                Patient p = ps.findById(a.getPatientId());
                return p == null ? "Patient not found" : p.getFullName();
            }),
            col("Doctor", a -> {
                Doctor d = ds.findDoctor(a.getDoctorId());
                return d == null ? "Doctor not found" : d.getFullName();
            }),
            col("Date", a -> a.getDate().toString()),
            col("Time", a -> a.getTime().toString()),
            col("Reason", Appointment::getReason),
            statusCol
        );

        Theme.styleTable(appointmentTable);
        colorStatusCells();
        VBox box = new VBox(10, form, new HBox(10, bookButton, rescheduleButton, cancelButton, noShowButton),
                appointmentTable);
        box.setPadding(new Insets(20));
        box.setBackground(new Background(new BackgroundFill(Theme.SURFACE, CornerRadii.EMPTY, Insets.EMPTY)));
        BorderPane.setMargin(box, new Insets(20));
        setCenter(box);
        appointmentTable.getSelectionModel().clearSelection();
        doctorCombo.setOnAction(e -> loadSlots());
        dateField.setOnAction(e -> loadSlots());
        bookButton.setOnAction(e -> onBook());
        rescheduleButton.setOnAction(e -> onReschedule());
        cancelButton.setOnAction(e -> onCancel());
        noShowButton.setOnAction(e -> onNoShow());
    }

    private void loadTable() {
        List<Appointment> all = new ArrayList<>();
        for (Patient p : ps.getAll()) {
            all.addAll(as.getByPatient(p.getId()));
        }
        appointmentTable.setItems(FXCollections.observableArrayList(all));
        appointmentTable.getSelectionModel().clearSelection();
    }

    private void loadSlots() {
        slotCombo.getItems().clear();
        try {
            if (doctorCombo.getValue() != null) {
                LocalDate d = Validator.parseDate(dateField.getText(), "Date");
                slotCombo.setItems(FXCollections.observableArrayList(
                        as.getAvailableSlots(doctorCombo.getValue().getId(), d)));
            }
        } catch (HospitalException e) {
            error(e);
        }
    }

    private void onBook() {
        try {
            Patient p = patientCombo.getValue();
            Doctor d = doctorCombo.getValue();
            LocalTime t = slotCombo.getValue();
            String reason = reasonField.getText().trim();
            if (p == null || d == null || t == null) {
                throw new ValidationException("Select a patient, a doctor and a free slot");
            }
            LocalDate date = Validator.parseDate(dateField.getText(), "Date");
            if (reason.isEmpty() || reason.contains(",")) {
                   throw new ValidationException("Reason is required and cannot contain commas");
            }
            Validator.validateAppointmentDate(date, t);
            Validator.validateAppointmentDate(date, t);
            as.book(p.getId(), d.getId(), date, t, reason,
            frame.getAuth().getCurrentWorker().getId());    
            
            Theme.showInfo(getScene().getWindow(), "Appointment booked successfully!");
            reasonField.clear();
            loadTable();
            loadSlots();
        } catch (SchedulingConflictException e) {
            error(e);
            loadSlots();
        } catch (HospitalException e) {
            error(e);
        }
    }

    private void onReschedule() {
        try {
            Appointment a = selected();
            LocalTime t = slotCombo.getValue();
            if (t == null) {
                throw new ValidationException("Select a free slot");
            }
            LocalDate date = Validator.parseDate(dateField.getText(), "Date");
            Validator.validateAppointmentDate(date, t);
            as.reschedule(a.getId(), date, t);
            loadTable();
            loadSlots();
        } catch (SchedulingConflictException e) {
            error(e);
            loadSlots();
        } catch (HospitalException e) {
            error(e);
        }
    }

    private void onCancel() {
        try {
            as.cancel(selected().getId());
            loadTable();
            loadSlots();
        } catch (HospitalException e) {
            error(e);
        }
    }

    private void onNoShow() {
        try {
            as.markNoShow(selected().getId());
            loadTable();
        } catch (HospitalException e) {
            error(e);
        }
    }

    private void error(Exception e) {
        Theme.showError(getScene().getWindow(), e.getMessage());
    }

    private Appointment selected() throws ValidationException {
        Validator.validateSelection(appointmentTable.getSelectionModel().getSelectedIndex());
        return appointmentTable.getSelectionModel().getSelectedItem();
    }

    private TableColumn<Appointment, String> col(String title, Function<Appointment, String> f) {
        TableColumn<Appointment, String> c = new TableColumn<>(title);
        c.setCellValueFactory(x -> new SimpleStringProperty(f.apply(x.getValue())));
        return c;
    }

    private void colorStatusCells() {
        statusCol.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(AppointmentStatus s, boolean empty) {
                super.updateItem(s, empty);
                setText(empty || s == null ? null : s.toString());
                if (s != null) {
                    setTextFill(switch (s) {
                        case SCHEDULED, CONFIRMED ->
                            Theme.PRIMARY;
                        case CHECKED_IN, IN_CONSULTATION ->
                            Theme.ACCENT;
                        case COMPLETED ->
                            Theme.SUCCESS;
                        case CANCELLED ->
                            Theme.DANGER;
                        case NO_SHOW ->
                            Theme.WARNING;
                    });
                }
            }
        });
    }

}
