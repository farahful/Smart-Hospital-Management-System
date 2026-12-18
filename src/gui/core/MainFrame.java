package gui.core;

import gui.people.*;
import javafx.scene.layout.Pane;
import service.people.*;
import java.util.function.BiConsumer;

public class MainFrame {

    private final AuthService auth;
    private final WorkerService workerService;
    private final PatientService patientService;
    private final DoctorService doctorService;
    private final DepartmentService departmentService;

    public MainFrame(AuthService auth, WorkerService workerService,
        PatientService patientService, DoctorService doctorService,DepartmentService departmentService) {

        this.auth = auth;
        this.workerService = workerService;
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.departmentService = departmentService;
    }

    public void buildPanels(MainFrame mainFrame, BiConsumer<String, Pane> addPanel) {

        addPanel.accept(MainFrame.LOGIN, new LoginPanel(mainFrame, auth));

        addPanel.accept(MainFrame.WORKERS, new WorkerPanel(mainFrame, workerService));

        addPanel.accept(MainFrame.PATIENTS, new PatientPanel(mainFrame, patientService));

        addPanel.accept(MainFrame.DOCTORS_DEPTS,new DoctorDepartmentPanel(mainFrame, doctorService, departmentService));
    }
}