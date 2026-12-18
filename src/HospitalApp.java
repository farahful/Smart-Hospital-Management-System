import exception.HospitalException;
import gui.core.MainFrame;
import gui.core.Theme;
import io.FileHandler;
import io.FileRepository;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Identifiable;
import model.billing.Bill;
import model.billing.Payment;
import model.clinic.Appointment;
import model.clinic.Consultation;
import model.clinic.QueueTicket;
import model.people.Department;
import model.people.Patient;
import model.pharmacy.Medicine;
import model.pharmacy.Prescription;
import model.staff.Worker;
import pattern.decorator.DailyPatientReport;
import pattern.decorator.DoctorWorkloadReport;
import pattern.decorator.PharmacyStockReport;
import pattern.decorator.RevenueReport;
import pattern.facade.HospitalFacade;
import pattern.factory.WorkerFactory;
import service.billing.BillingService;
import service.clinic.AppointmentService;
import service.clinic.CheckInService;
import service.clinic.ConsultationService;
import service.clinic.PatientDirectory;
import service.clinic.QueueManager;
import service.people.AuthService;
import service.people.DepartmentService;
import service.people.DoctorService;
import service.people.PatientService;
import service.people.WorkerService;
import service.pharmacy.DashboardService;
import service.pharmacy.InventoryService;
import service.pharmacy.PharmacyService;
import service.pharmacy.PrescriptionService;
import service.pharmacy.ReportService;
import util.IdGenerator;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;

// application entry point: wires repositories, services, patterns, global error handler, and MainFrame
public class HospitalApp extends Application {
    private static FileHandler sharedFileHandler;

    public static void main(String[] args) {
        setupGlobalErrorHandler();
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        try {
            // 1) ensure data/ folder exists
            FileHandler fh = new FileHandler();
            sharedFileHandler = fh;
            fh.ensureDataFolder();

            // 2) load repositories in Conventions load order
            FileRepository<Department> deptRepo = new FileRepository<>("departments.csv", fh, Department::fromCsv);
            FileRepository<Worker> workerRepo = new FileRepository<>("workers.csv", fh, Worker::fromCsv);
            FileRepository<Patient> patientRepo = new FileRepository<>("patients.csv", fh, Patient::fromCsv);
            FileRepository<Medicine> medicineRepo = new FileRepository<>("medicines.csv", fh, Medicine::fromCsv);
            FileRepository<Appointment> apptRepo = new FileRepository<>("appointments.csv", fh, Appointment::fromCsv);
            FileRepository<QueueTicket> queueRepo = new FileRepository<>("queue.csv", fh, QueueTicket::fromCsv);
            FileRepository<Consultation> consultRepo = new FileRepository<>("consultations.csv", fh, Consultation::fromCsv);
            FileRepository<Prescription> rxRepo = new FileRepository<>("prescriptions.csv", fh, Prescription::fromCsv);
            FileRepository<Bill> billRepo = new FileRepository<>("bills.csv", fh, Bill::fromCsv);
            FileRepository<Payment> paymentRepo = new FileRepository<>("payments.csv", fh, Payment::fromCsv);

            int totalSkipped = deptRepo.getSkippedLines() + workerRepo.getSkippedLines()
                    + patientRepo.getSkippedLines() + medicineRepo.getSkippedLines()
                    + apptRepo.getSkippedLines() + queueRepo.getSkippedLines()
                    + consultRepo.getSkippedLines() + rxRepo.getSkippedLines()
                    + billRepo.getSkippedLines() + paymentRepo.getSkippedLines();

            // 3) build IdGenerator registered with all loaded IDs so new IDs never collide
            IdGenerator idGen = new IdGenerator(new HashMap<>());
            registerIds(idGen, deptRepo.findAll(), workerRepo.findAll(), patientRepo.findAll(),
                    medicineRepo.findAll(), apptRepo.findAll(), queueRepo.findAll(),
                    consultRepo.findAll(), rxRepo.findAll(), billRepo.findAll(), paymentRepo.findAll());

            // create services and wire circular references via setters
            WorkerFactory workerFactory = new WorkerFactory(idGen);
            WorkerService workerService = new WorkerService(workerRepo, workerFactory);
            AuthService authService = new AuthService(workerService);
            DepartmentService deptService = new DepartmentService(deptRepo, workerService, idGen);
            DoctorService doctorService = new DoctorService(workerService, deptService);
            PatientService patientService = new PatientService(patientRepo, idGen);

            AppointmentService apptService = new AppointmentService(apptRepo, patientService, doctorService, idGen);
            patientService.setAppointmentService(apptService);
            doctorService.setAppointmentService(apptService);

            QueueManager queueManager = new QueueManager(queueRepo);
            CheckInService checkInService = new CheckInService(queueManager, apptService, patientService, doctorService, idGen);
            ConsultationService consultService = new ConsultationService(consultRepo, queueManager, apptService, idGen);
            PatientDirectory patientDirectory = new PatientDirectory(patientService, apptService, consultService);

            InventoryService inventoryService = new InventoryService(medicineRepo, idGen);
            PrescriptionService rxService = new PrescriptionService(rxRepo, inventoryService, patientService, idGen);
            PharmacyService pharmacyService = new PharmacyService(rxService, inventoryService);

            BillingService billingService = new BillingService(billRepo, paymentRepo, consultService, doctorService, idGen);
            billingService.setAuthService(authService);
            pharmacyService.setBillingService(billingService);

            // 4) register reports and create dashboard (DashboardService self registers as a QueueManager observer)
            ReportService reportService = new ReportService(fh, authService);
            reportService.register("Patients and Appointments", new DailyPatientReport(patientService, apptService));
            reportService.register("Revenue", new RevenueReport(billingService));
            reportService.register("Pharmacy Stock", new PharmacyStockReport(inventoryService));
            reportService.register("Doctor Workload", new DoctorWorkloadReport(consultService, doctorService));

            DashboardService dashboardService = new DashboardService(
                    patientService, apptService, queueManager, billingService, inventoryService, doctorService);

            // 5) create Facade
            HospitalFacade facade = new HospitalFacade(
                    patientService, apptService, checkInService, consultService,
                    pharmacyService, billingService, reportService);

            // 6) launch MainFrame inside the Stage
            MainFrame mainFrame = new MainFrame(
                    authService, facade,
                    workerService, patientService, doctorService, deptService,
                    apptService, checkInService, queueManager, consultService,
                    patientDirectory, inventoryService, rxService, pharmacyService,
                    dashboardService, reportService, billingService);

            Scene scene = new Scene(mainFrame, 1280, 740);
            Theme.apply(scene);

            stage.setTitle("Smart Hospital Management System");
            stage.setMinWidth(1040);
            stage.setMinHeight(680);
            stage.setScene(scene);
            stage.show();

            showStartupWarnings(stage, totalSkipped);
        } catch (HospitalException e) {
            Theme.showError(stage, "Startup failed: " + e.getMessage());
        }
    }

    private static void registerIds(IdGenerator idGen, List<? extends Identifiable>... lists) {
        for (List<? extends Identifiable> list : lists) {
            for (Identifiable item : list) {
                idGen.register(item.getId());
            }
        }
    }

    // catches unexpected runtime errors so the UI stays alive and logs details to data/error.log
    private static void setupGlobalErrorHandler() {
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            logError(throwable);
            String msg = throwable.getMessage() != null ? throwable.getMessage() : throwable.getClass().getSimpleName();
            Platform.runLater(() -> Theme.showError(null,
                    "An unexpected error occurred and was logged to data/error.log:\n" + msg));
        });
    }

    private static void logError(Throwable throwable) {
        try {
            FileHandler fh = sharedFileHandler != null ? sharedFileHandler : new FileHandler();
            StringWriter sw = new StringWriter();
            throwable.printStackTrace(new PrintWriter(sw));
            fh.appendLine("error.log", "[" + LocalDateTime.now() + "] " + sw);
        } catch (HospitalException ignored) {
        }
    }

    private static void showStartupWarnings(Stage owner, int skippedLines) {
        if (skippedLines > 0) {
            Theme.showWarning(owner,
                    skippedLines + " corrupted record(s) were skipped while loading data files.");
        }
    }
}