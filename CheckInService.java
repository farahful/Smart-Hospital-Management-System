/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.finalproject;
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
    
    public QueueTicket checkIn(String appointmentId){
        for(Appointment a : new appointmentService.findById(appointmentId)){
            if((a.getStatus()==AppointmentStatus.CONFIRMED
                    ||a.getStatus()==AppointmentStatus.SCHEDULED)
                    &&a.getDate()==LocalDate.now()){
                a.changeStatus(AppointmentStatus.CHECKED_IN);
                QueueTicket t=new QueueTicket(idGenerator.nextId("TKT"),a.getPatientId(),a.getDoctorId(),
                a.getId(),Priority.NORMAL,LocalDateTime.now());
                queueManager.enqueue(t);  
                return t;
            }
            
            
        }
        return null;
        
    }
    
    public void setPriority(String ticketNo,Priority p){
        QueueTicket t= queueManager.findByNumber(ticketNo);
         if (t == null) {
            throw new RecordNotFoundException("Ticket", ticketNo);
        }
        t.setPriority(p);  
        
    }
    public void cancelCheckIn(String ticketNo){
         QueueTicket t=queueManager.findByNumber(ticketNo);
         if (t == null) {
            throw new RecordNotFoundException("Ticket", ticketNo);
        }
        queueManager.cancel(ticketNo);                                       

        if (!t.getAppointmentId().isEmpty()) {                              
            appointmentService.changeStatus(t.getAppointmentId(), AppointmentStatus.CANCELLED;
        }
    }
    public QueueTicket walkIn(String patientId, String doctorId,Priority p){
         if (patientService.findById(patientId) == null) {
            throw new RecordNotFoundException("Patient", patientId);
        }
        if (doctorService.findById(doctorId) == null) {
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
