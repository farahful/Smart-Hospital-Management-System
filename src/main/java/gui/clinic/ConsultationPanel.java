package gui.clinic;

import exception.HospitalException;
import exception.ValidationException;
import gui.core.MainFrame;
import gui.core.Refreshable;
import gui.core.Theme;
import model.billing.Bill;
import model.clinic.TicketStatus;
import model.clinic.Consultation;
import model.clinic.QueueTicket;
import model.clinic.VitalSigns;
import model.people.Patient;
import model.staff.Doctor;
import pattern.facade.HospitalFacade;
import service.clinic.ConsultationService;
import service.clinic.QueueManager;
import service.people.AuthService;
import service.people.PatientService;
import util.Validator;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class ConsultationPanel extends BorderPane implements Refreshable {
    private final MainFrame frame;
    private final ConsultationService cs;
    private final PatientService ps;
    private final QueueManager qm;
    private final HospitalFacade facade;
    private final AuthService auth;
    private final Label patientInfoLabel = new Label("Press \"Call next\"");
    private final Label allergiesLabel = new Label();
    private final Label vitalsWarningLabel = new Label();
    private final TextField tempField = new TextField();
    private final TextField sysField = new TextField();
    private final TextField diaField = new TextField();
    private final TextField hrField = new TextField();
    private final TextField weightField = new TextField();
    private final TextField heightField = new TextField();
    private final TextArea symptomsArea = new TextArea();
    private final TextArea diagnosisArea = new TextArea();
    private final TextArea notesArea = new TextArea();
    private final TextField followUpField = new TextField();
    private final TableView<Consultation> historyTable = new TableView<>();
    private final Button callNextButton = new Button("Call next");
    private final Button saveButton = new Button("Save");
    private final Button prescribeButton = new Button("Prescribe");
    private final Button finishButton = new Button("Finish");
    private final TextField[] vitalFields = { tempField, sysField, diaField, hrField, weightField, heightField };
    private Consultation current;

    public ConsultationPanel(MainFrame frame, ConsultationService cs, PatientService ps, QueueManager qm,
            HospitalFacade facade, AuthService auth) {
        this.frame = frame;
        this.cs = cs;
        this.ps = ps;
        this.qm = qm;
        this.facade = facade;
        this.auth = auth;
        initUI();
    }

    private void initUI() {
        setTop(Theme.createHeader("Consultation"));
        setBackground(new Background(new BackgroundFill(Theme.BACKGROUND, CornerRadii.EMPTY, Insets.EMPTY)));
        patientInfoLabel.setFont(Theme.LABEL_FONT);
        patientInfoLabel.setTextFill(Theme.TEXT);
        allergiesLabel.setFont(Theme.LABEL_FONT);
        allergiesLabel.setTextFill(Theme.DANGER);
        vitalsWarningLabel.setFont(Theme.LABEL_FONT);
        vitalsWarningLabel.setTextFill(Theme.WARNING);
        for (Node n : new Node[] { tempField, sysField, diaField, hrField, weightField, heightField,
                symptomsArea, diagnosisArea, notesArea, followUpField }) {
            Theme.styleField(n);
        }
        String[] prompts = { "Temp", "Systolic", "Diastolic", "Heart rate", "Weight kg", "Height cm" };
        for (int i = 0; i < 6; i++) {
            vitalFields[i].setPromptText(prompts[i]);
        }
        symptomsArea.setPromptText("Symptoms");
        diagnosisArea.setPromptText("Diagnosis");
        notesArea.setPromptText("Notes (optional)");
        followUpField.setPromptText("Follow-up yyyy-MM-dd (optional)");
        for (TextArea a : new TextArea[] { symptomsArea, diagnosisArea, notesArea }) {
            a.setPrefRowCount(3);
        }

        historyTable.getColumns().addAll(col("Date", c -> c.getStartTime().toLocalDate().toString()),
                col("Doctor", Consultation::getDoctorId), col("Diagnosis", Consultation::getDiagnosis));
        Theme.styleTable(historyTable);
        for (Button b : new Button[] { callNextButton, saveButton, prescribeButton, finishButton }) {
            Theme.styleButton(b);
        }

        VBox box = new VBox(10, patientInfoLabel, allergiesLabel, new HBox(10, tempField, sysField, diaField),
                new HBox(10, hrField, weightField, heightField), vitalsWarningLabel, symptomsArea, diagnosisArea, notesArea,
                followUpField, new HBox(10, callNextButton, saveButton, prescribeButton, finishButton),
                historyTable);
        box.setPadding(new Insets(20));
        box.setBackground(new Background(new BackgroundFill(Theme.SURFACE, CornerRadii.EMPTY, Insets.EMPTY)));
        BorderPane.setMargin(box, new Insets(20));
        setCenter(box);

        callNextButton.setOnAction(e -> onCallNext());
        saveButton.setOnAction(e -> onSave());
        prescribeButton.setOnAction(e -> onPrescribe());
        finishButton.setOnAction(e -> onFinish());
        load(null);
    }


    private void load(Consultation c) {
        current = c;
        for (TextField f : vitalFields) {
            f.clear();
        }
        symptomsArea.clear();
        diagnosisArea.clear();
        notesArea.clear();
        followUpField.clear();
        historyTable.getItems().clear();
        patientInfoLabel.setText("Press \"Call next\"");
        allergiesLabel.setText("");
        vitalsWarningLabel.setText("");
        if (c != null) {
            loadPatient(ps.findById(c.getPatientId()));
            symptomsArea.setText(c.getSymptoms());
            diagnosisArea.setText(c.getDiagnosis());
            notesArea.setText(c.getNotes());
            if (c.getFollowUpDate() != null) {
                followUpField.setText(c.getFollowUpDate().toString());
            }
            VitalSigns v = c.getVitals();
            if (v != null) {
                String[] s = { "" + v.getTemperature(), "" + v.getSystolic(), "" + v.getDiastolic(),
                        "" + v.getHeartRate(), "" + v.getWeightKg(), "" + v.getHeightCm() };
                for (int i = 0; i < 6; i++) {
                    vitalFields[i].setText(s[i]);
                }
                warn(v);
            }
        }
        callNextButton.setDisable(c != null);
        saveButton.setDisable(c == null);
        prescribeButton.setDisable(c == null);
        finishButton.setDisable(c == null);
    }

    private void loadPatient(Patient p) {
        String allergies = p.getAllergies().isEmpty() ? "none" : String.join(", ", p.getAllergies());
        patientInfoLabel.setText(p.getFullName() + ", " + p.getAge() + " years, blood " + p.getBloodType());
        allergiesLabel.setText("ALLERGIES: " + allergies);
        historyTable.setItems(FXCollections.observableArrayList(cs.getHistory(p.getId())));
    }

    private void onCallNext() {
        try {
            if (current != null) {
                throw new ValidationException("Finish the current consultation first");
            }
            String docId = auth.getCurrentWorker().getId();
            QueueTicket t = qm.getCurrent(docId);
            if (t == null || t.getStatus() != TicketStatus.CALLED) {
                t = qm.callNext(docId);
            }
            load(cs.startConsultation(t.getTicketNo()));
        } catch (HospitalException e) {
            error(e);
        }
    }

    private void onSave() {
        try {
            readForm();
            cs.saveDraft(current);
        } catch (HospitalException e) {
            error(e);
        }
    }

    private void onPrescribe() {
        try {
            readForm();
            cs.saveDraft(current);
            frame.getPrescriptionPanel().setConsultation(current.getId());
            frame.showPanel(MainFrame.PRESCRIPTION);
        } catch (HospitalException e) {
            error(e);
        }
    }

    private void onFinish() {
        try {
            readForm();
            cs.saveDraft(current);
            facade.completeVisit(current.getId());
            Theme.showInfo(getScene().getWindow(), "Visit completed. Bill created.");
            load(null);
        } catch (HospitalException e) {
            error(e);
        }
    }

    private void readForm() throws HospitalException {
        current.setSymptoms(text(symptomsArea));
        current.setDiagnosis(text(diagnosisArea));
        current.setNotes(text(notesArea));
        VitalSigns v = null;
        if (!tempField.getText().isBlank()) {
            double temp = Validator.parseDouble(tempField.getText(), "Temperature");
            int sys = Validator.parseInt(sysField.getText(), "Systolic");
            int dia = Validator.parseInt(diaField.getText(), "Diastolic");
            int hr = Validator.parseInt(hrField.getText(), "Heart rate");
            double w = Validator.parseDouble(weightField.getText(), "Weight");
            double h = Validator.parseDouble(heightField.getText(), "Height");
           v = new VitalSigns.Builder()
        .temperature(temp)
        .bloodPressure(sys, dia)
        .heartRate(hr)
        .weightKg(w)
        .heightCm(h)
        .build();   // validates through Validator.validateVitals inside the constructor
        }
        current.setVitals(v);
        warn(v);
        String f = followUpField.getText().trim();
        LocalDate date = f.isEmpty() ? null : Validator.parseDate(f, "Follow-up date");
        if (date != null && !date.isAfter(LocalDate.now())) {
            throw new ValidationException("Follow-up date must be after today");
        }
        current.setFollowUpDate(date);
    }

    /** Abnormal vitals are shown in Theme.WARNING. */
    private void warn(VitalSigns v) {
        vitalsWarningLabel.setText(v != null && v.isAbnormal() ? "Abnormal vitals" : "");
    }

    /** One line without commas, so it fits in the CSV file. */
    private String text(TextArea a) {
        return a.getText().replace('\n', ' ').replace(',', ';').trim();
    }

    private TableColumn<Consultation, String> col(String title, Function<Consultation, String> f) {
        TableColumn<Consultation, String> c = new TableColumn<>(title);
        c.setCellValueFactory(x -> new SimpleStringProperty(f.apply(x.getValue())));
        return c;
    }

    @Override
public void refresh() {
    Consultation open = cs.findOpenByDoctor(auth.getCurrentWorker().getId());
    load(open);              // null means nothing is open: idle screen, Call next enabled
}

private void error(Exception e) {
    Theme.showError(getScene().getWindow(), e.getMessage());
    if (current != null) {
        Consultation stored = cs.findById(current.getId());
        if (current.isFinished() || (stored != null && stored.isFinished())) {
            load(null);      // the visit is finished, so the form is stale
        }
    }
}

}