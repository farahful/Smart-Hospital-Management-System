package service.clinic;

import exception.HospitalException;
import exception.InvalidOperationException;
import exception.RecordNotFoundException;
import io.Repository;
import model.clinic.AppointmentStatus;
import model.clinic.Consultation;
import model.clinic.QueueTicket;
import model.clinic.TicketStatus;
import util.IdGenerator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ConsultationService {

    private Repository<Consultation> consultationRepo;
    private QueueManager queueManager;
    private AppointmentService appointmentService;
    private IdGenerator idGenerator;

    public ConsultationService(Repository <Consultation> consultationRepo, QueueManager queueManager, AppointmentService appointmentService, IdGenerator idGenerator) {
        if (consultationRepo == null) {
            throw new IllegalArgumentException("Consultation repo Can't be null");
        }
        if (queueManager == null || idGenerator == null || appointmentService == null) {
            throw new IllegalArgumentException("Check In Service dependencies must not be null");
        }
        this.consultationRepo = consultationRepo;
        this.queueManager = queueManager;
        this.appointmentService = appointmentService;
        this.idGenerator = idGenerator;
    }

   public Consultation startConsultation(String ticketNo) throws HospitalException {
        QueueTicket t = queueManager.findByNumber(ticketNo);
        if (t == null) {
            throw new RecordNotFoundException("Ticket", ticketNo);
        }
        if (t.getStatus() != TicketStatus.CALLED) {
            throw new InvalidOperationException("start Consultation", "Ticket must be Called");
        }
        Consultation c = new Consultation(idGenerator.nextId("CON"), t.getAppointmentId(), t.getPatientId(),
                 t.getDoctorId(), LocalDateTime.now());

        consultationRepo.add(c);                                // was never saved
        queueManager.markStatus(ticketNo, TicketStatus.IN_CONSULTATION);
        if (!t.getAppointmentId().isEmpty()) {                 // walk-ins have no appointment
            appointmentService.changeStatus(t.getAppointmentId(), AppointmentStatus.IN_CONSULTATION);

        }

        return c;
    }

    public void saveDraft(Consultation c) throws HospitalException {
        consultationRepo.update(c);
    }

    public void finishConsultation(String id) throws HospitalException {
        Consultation c = consultationRepo.findById(id);
        if (c == null) {
            throw new RecordNotFoundException("Consultation", id);
        }
        c.finish();
        consultationRepo.update(c);
        QueueTicket t = queueManager.getCurrent(c.getDoctorId());   
        if (t != null) {
            queueManager.markStatus(t.getTicketNo(), TicketStatus.DONE);
        }
        if (!c.getAppointmentId().isEmpty()) {
            appointmentService.changeStatus(c.getAppointmentId(), AppointmentStatus.COMPLETED);
        }
    }

    public Consultation findById(String id){
        return consultationRepo.findById(id);
    }
    public Consultation findOpenByDoctor(String doctorId){
        for (Consultation c : consultationRepo.findAll()) {
            if (c.getDoctorId().equals(doctorId) && !c.isFinished()) return c;
        }
        return null;
        
    }
    public List<Consultation> getHistory(String patientId){
        List<Consultation> result = new ArrayList<>();
        for(Consultation c:consultationRepo.findAll()){
            if(c.getPatientId().equals(patientId))
                result.add(c);
        }
         result.sort((a, b) -> b.getStartTime().compareTo(a.getStartTime()));
        return result;
    }
    public List<Consultation> getByDoctor(String doctorId,LocalDate d){
        
        List<Consultation> result = new ArrayList<>();
        for(Consultation c:consultationRepo.findAll()){
            if(c.getDoctorId().equals(doctorId)&& c.getStartTime().toLocalDate().equals(d))
                result.add(c);
        }
        return result;
    }
    
}
