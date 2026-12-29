package service.clinic;

import exception.HospitalException;
import exception.InvalidOperationException;
import exception.RecordNotFoundException;
import model.clinic.Appointment;
import model.clinic.AppointmentStatus;
import model.clinic.Priority;
import model.clinic.QueueTicket;
import model.people.Patient;
import model.staff.Doctor;
import service.people.DoctorService;
import service.people.PatientService;
import util.IdGenerator;

import java.time.LocalTime;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class CheckInService {
    private QueueManager queueManager;
    private AppointmentService appointmentService;
    private PatientService patientService;
    private DoctorService doctorService;
    private IdGenerator idGenerator;

    public CheckInService(QueueManager queueManager, AppointmentService appointmentService, PatientService patientService, DoctorService doctorService, IdGenerator idGenerator) {
        if (queueManager == null || patientService == null
            || doctorService == null || idGenerator == null||appointmentService==null) {
        throw new IllegalArgumentException("Check In Service dependencies must not be null");
    }
        this.queueManager = queueManager;
        this.appointmentService = appointmentService;
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.idGenerator = idGenerator;
    }
    
   public QueueTicket checkIn(String appointmentId) throws HospitalException {
        Appointment a = appointmentService.findById(appointmentId);
        if (a == null) {
            throw new RecordNotFoundException("Appointment", appointmentId);
        }
        if (a.getStatus() != AppointmentStatus.CONFIRMED && a.getStatus() != AppointmentStatus.SCHEDULED) {
            throw new InvalidOperationException("Check-in", "Cannot check in a " + a.getStatus() + " appointment");
        }
        if (!a.getDate().equals(LocalDate.now())) {
            throw new InvalidOperationException("Check-in", "Check-in is only allowed on the appointment day");
        }
        QueueTicket t = new QueueTicket(idGenerator.nextId("TKT"), a.getPatientId(), a.getDoctorId(),
                a.getId(), Priority.NORMAL, LocalDateTime.now());
        queueManager.enqueue(t);
        appointmentService.changeStatus(a.getId(), AppointmentStatus.CHECKED_IN);   // saved through the service
        return t;
    }
   public void setPriority(String ticketNo,Priority p) throws HospitalException {
         queueManager.setPriority(ticketNo, p);  
        
    }
    public void cancelCheckIn(String ticketNo) throws HospitalException {
         QueueTicket t=queueManager.findByNumber(ticketNo);
         if (t == null) {
            throw new RecordNotFoundException("Ticket", ticketNo);
        }
        queueManager.cancel(ticketNo);                                       

        if (!t.getAppointmentId().isEmpty()) {                              
            appointmentService.changeStatus(t.getAppointmentId(), AppointmentStatus.CANCELLED);
        }
    }
    public QueueTicket walkIn(String patientId, String doctorId,Priority p) throws HospitalException {
         if (patientService.findById(patientId) == null) {
            throw new RecordNotFoundException("Patient", patientId);
        }
        if (doctorService.findDoctor(doctorId) == null) {
            throw new RecordNotFoundException("Doctor", doctorId);
        }
        if (!doctorService.isAvailableNow(doctorId)) {
            throw new InvalidOperationException("Walk-in", "Doctor is not available now");
        }

        QueueTicket t = new QueueTicket(
                idGenerator.nextId("TKT"), patientId, doctorId,
                "", p, LocalDateTime.now());                                  // "" = no appointment
        return queueManager.enqueue(t);
    }
    
}
