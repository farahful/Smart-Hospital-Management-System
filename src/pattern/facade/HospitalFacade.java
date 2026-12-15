package pattern.facade;

import exception.HospitalException;
import model.billing.Bill;
import model.clinic.Appointment;
import model.clinic.QueueTicket;
import model.people.Patient;
import service.billing.BillingService;
import service.clinic.AppointmentService;
import service.clinic.CheckInService;
import service.clinic.ConsultationService;
import service.people.PatientService;
import service.pharmacy.PharmacyService;
import service.pharmacy.ReportService;
import java.time.LocalDate;
import java.time.LocalTime;

// structural Pattern (Facade): simplifies multi service hospital workflows into single panel calls
public class HospitalFacade {
    private final PatientService patientService;
    private final AppointmentService appointmentService;
    private final CheckInService checkInService;
    private final ConsultationService consultationService;
    private final PharmacyService pharmacyService;
    private final BillingService billingService;
    private final ReportService reportService;

    public HospitalFacade(PatientService patientService, AppointmentService appointmentService,
                          CheckInService checkInService, ConsultationService consultationService,
                          PharmacyService pharmacyService, BillingService billingService,
                          ReportService reportService) {
        this.patientService = patientService;
        this.appointmentService = appointmentService;
        this.checkInService = checkInService;
        this.consultationService = consultationService;
        this.pharmacyService = pharmacyService;
        this.billingService = billingService;
        this.reportService = reportService;
    }

    // registers patient first, if booking fails, the patient stays saved and the error explains why
    public Appointment registerAndBook(Patient p, String doctorId, LocalDate d, LocalTime t,
                                       String reason, String workerId) throws HospitalException {
        Patient registered = patientService.registerPatient(p);
        return appointmentService.book(registered.getId(), doctorId, d, t, reason, workerId);
    }

    // checks in the appointment and enqueues a ticket (QueueManager automatically notifies observers)
    public QueueTicket checkInAndNotify(String appointmentId) throws HospitalException {
        return checkInService.checkIn(appointmentId);
    }

    // finishes consultation then creates its bill; if billing fails, consultation stays completed
    public Bill completeVisit(String consultationId) throws HospitalException {
        consultationService.finishConsultation(consultationId);
        return billingService.createBill(consultationId);
    }

    // generates and saves both daily summary reports into data/
    public String runDailyClose(LocalDate d) throws HospitalException {
        String revenue = reportService.generate("Revenue", d, d);
        String patients = reportService.generate("Patients and Appointments", d, d);

        reportService.export("Revenue", d, d, "data/daily_revenue_" + d + ".txt");
        reportService.export("Patients and Appointments", d, d, "data/daily_patients_" + d + ".txt");

        return revenue + System.lineSeparator() + System.lineSeparator() + patients;
    }
}