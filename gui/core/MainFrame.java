
// ============================================================================
//  MainFrame - NADA's part [N]
//  MainFrame.java is created by Farah. Paste the pieces below into her file.
//  This is a snippet, not a full class.
// ============================================================================

// ---- 1) imports to add at the top of MainFrame.java --------------------------
import gui.AppointmentPanel;
import gui.CheckInPanel;
import gui.ConsultationPanel;
import gui.DirectoryPanel;
import gui.QueueDisplayPanel;
import service.AppointmentService;
import service.CheckInService;
import service.ConsultationService;
import service.DoctorService;
import service.PatientDirectory;
import service.PatientService;
import service.QueueManager;


private final PatientService patientService;
private final DoctorService doctorService;
private final AppointmentService appointmentService;
private final CheckInService checkInService;
private final QueueManager queueManager;
private final ConsultationService consultationService;
private final PatientDirectory patientDirectory;


//   private void buildPanels() {
//  
//
//       // ---- [N] clinic panels ----
         addPanel(APPOINTMENTS,
                 new AppointmentPanel(this, appointmentService, patientService, doctorService));

         addPanel(CHECKIN,
                 new CheckInPanel(this, checkInService, appointmentService, patientService, doctorService));

         // QueueDisplayPanel registers itself with queueManager.addObserver(this) in its own constructor
         addPanel(QUEUE,
                 new QueueDisplayPanel(this, queueManager, doctorService, auth));

         addPanel(CONSULTATION,
                 new ConsultationPanel(this, consultationService, patientService, queueManager, facade, auth));

         addPanel(DIRECTORY,
                 new DirectoryPanel(this, patientDirectory));
//
