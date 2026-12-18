package gui.clinic;

import exception.HospitalException;
import exception.ValidationException;
import gui.core.MainFrame;
import gui.core.Refreshable;
import gui.core.Theme;
import model.clinic.Priority;
import model.clinic.QueueTicket;
import model.people.Patient;
import model.staff.Doctor;
import model.staff.Role;
import model.staff.Worker;
import pattern.observer.IQueueObserver;
import service.clinic.QueueManager;
import service.people.AuthService;
import service.people.DoctorService;
import util.Validator;

import java.util.*;
import java.util.function.Function;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class QueueDisplayPanel extends BorderPane implements Refreshable, IQueueObserver {
    private final QueueManager queueManager;
    private final DoctorService doctorService;
    private final AuthService auth;
    private final ComboBox<Doctor> doctorCombo = new ComboBox<>();
    private final Label nowServingLabel = new Label();
    private final TableView<QueueTicket> waitingTable = new TableView<>();
    private final Button callNextButton = new Button("Call next");
    private final Button skipButton = new Button("Skip");
    private final Button cancelButton = new Button("Cancel");

    public QueueDisplayPanel(MainFrame frame, QueueManager qm, DoctorService ds, AuthService auth) {
        this.queueManager = qm;
        this.doctorService = ds;
        this.auth = auth;
        initUI();
        qm.addObserver(this);
    }

    private void initUI() {
        setTop(Theme.createHeader("Queue"));
        setBackground(new Background(new BackgroundFill(Theme.BACKGROUND, CornerRadii.EMPTY, Insets.EMPTY)));
        nowServingLabel.setFont(Theme.TITLE_FONT);
        Theme.styleField(doctorCombo);
        waitingTable.getColumns().addAll(col("Ticket", QueueTicket::getTicketNo),
                col("Patient", QueueTicket::getPatientId), col("Priority", t -> t.getPriority().toString()),
                col("Waiting since", t -> t.getArrivalTime().toLocalTime().toString()));
        Theme.styleTable(waitingTable);
        Theme.styleButton(callNextButton);
        Theme.styleButton(skipButton);
        Theme.styleDangerButton(cancelButton);

        VBox box = new VBox(10, doctorCombo, nowServingLabel, waitingTable,
                new HBox(10, callNextButton, skipButton, cancelButton));
        box.setPadding(new Insets(20));
        box.setBackground(new Background(new BackgroundFill(Theme.SURFACE, CornerRadii.EMPTY, Insets.EMPTY)));
        BorderPane.setMargin(box, new Insets(20));
        setCenter(box);

        doctorCombo.setOnAction(e -> load());
        callNextButton.setOnAction(e -> onCallNext());
        skipButton.setOnAction(e -> onSkip());
        cancelButton.setOnAction(e -> onCancel());
    }

    @Override
    public void refresh() {
        Worker w = auth.getCurrentWorker();
        List<Doctor> list = new ArrayList<>();
        for (Doctor d : doctorService.getAllDoctors()) {
            if (w.getRole() != Role.DOCTOR || d.getId().equals(w.getId())) {
                list.add(d);
            }
        }
        doctorCombo.setItems(FXCollections.observableArrayList(list));
        doctorCombo.setDisable(w.getRole() == Role.DOCTOR);
        if (!list.isEmpty()) {
            doctorCombo.setValue(list.get(0));
        }
        load();
    }

    private void load() {
        Doctor d = doctorCombo.getValue();
        show(d == null ? new ArrayList<>() : queueManager.getWaiting(d.getId()));
    }

    @Override
    public void onQueueChanged(String doctorId, List<QueueTicket> waiting) {
        Platform.runLater(() -> {
            if (doctorCombo.getValue() != null && doctorCombo.getValue().getId().equals(doctorId)) {
                show(waiting);
            }
        });
    }

    private void show(List<QueueTicket> waiting) {
        QueueTicket cur = doctorCombo.getValue() == null ? null : queueManager.getCurrent(doctorCombo.getValue().getId());
        boolean viewOnly = auth.getCurrentWorker().getRole() == Role.RECEPTIONIST;
        waitingTable.setItems(FXCollections.observableArrayList(waiting));
        nowServingLabel.setText(cur == null ? "-" : "Now serving: " + cur.getTicketNo());
        callNextButton.setDisable(viewOnly || waiting.isEmpty());
        skipButton.setDisable(viewOnly || cur == null);
        cancelButton.setDisable(viewOnly);
    }

    private void onCallNext() {
        try {
            queueManager.callNext(doctorCombo.getValue().getId());
            load();
        } catch (HospitalException e) {
            error(e);
        }
    }

    private void onSkip() {
        try {
            QueueTicket cur = queueManager.getCurrent(doctorCombo.getValue().getId());
            if (cur == null) {
                throw new ValidationException("No called patient to skip");
            }
            queueManager.skip(cur.getTicketNo());
            load();
        } catch (HospitalException e) {
            error(e);
        }
    }

    private void onCancel() {
        try {
            Validator.validateSelection(waitingTable.getSelectionModel().getSelectedIndex());
            queueManager.cancel(waitingTable.getSelectionModel().getSelectedItem().getTicketNo());
            load();
        } catch (HospitalException e) {
            error(e);
        }
    }

    private TableColumn<QueueTicket, String> col(String title, Function<QueueTicket, String> f) {
        TableColumn<QueueTicket, String> c = new TableColumn<>(title);
        c.setCellValueFactory(x -> new SimpleStringProperty(f.apply(x.getValue())));
        return c;
    }

    private void error(Exception e) {
        Theme.showError(getScene().getWindow(), e.getMessage());
    }
}
