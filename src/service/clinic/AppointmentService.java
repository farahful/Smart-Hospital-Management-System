package service.clinic;

import exception.HospitalException;
import exception.InvalidOperationException;
import exception.RecordNotFoundException;
import exception.SchedulingConflictException;
import exception.ValidationException;
import io.Repository;
import model.clinic.Appointment;
import model.clinic.AppointmentStatus;
import model.people.Patient;
import model.staff.Doctor;
import service.people.DoctorService;
import service.people.PatientService;
import util.IdGenerator;
import util.Validator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AppointmentService {

    private Repository<Appointment> appointmentRepo;//design pattern
    private PatientService patientService;
    private DoctorService doctorService;
    private IdGenerator idGenerator;

    public AppointmentService(Repository<Appointment> appointmentRepo, PatientService patientService, DoctorService doctorService, IdGenerator idGenerator) {
        if (appointmentRepo == null) {
            throw new IllegalArgumentException("Appointment repository must not be null");
        }
        if (patientService == null) {
            throw new IllegalArgumentException("PatientService must not be null");
        }
        if (doctorService == null) {
            throw new IllegalArgumentException("DoctorService must not be null");
        }
        if (idGenerator == null) {
            throw new IllegalArgumentException("IdGenerator must not be null");
        }

        this.appointmentRepo = appointmentRepo;
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.idGenerator = idGenerator;
    }

    public Appointment book(String patientId, String doctorId, LocalDate d, LocalTime t,
            String reason, String workerId) throws HospitalException {
        if (patientService.findById(patientId) == null) {
            throw new RecordNotFoundException("Patient", patientId);
        }
        Doctor doc = doctorService.findDoctor(doctorId);
        if (doc == null) {
            throw new RecordNotFoundException("Doctor", doctorId);
        }
        if (!doc.isActive() || !doc.isAvailable(d, t)) {
            throw new ValidationException("Doctor is not available at this time");
        }
        Validator.validateAppointmentDate(d, t);
        if (reason == null || reason.isBlank()) {
            throw new ValidationException("Invalid reason: must not be empty");
        }

        List<Appointment> dayList = new ArrayList<>();
        for (Appointment a : getByDoctor(doctorId, d)) {
            if (a.getStatus() != AppointmentStatus.CANCELLED) {
                dayList.add(a);
            }
        }
        for (Appointment a : dayList) {
            if (a.getTime().equals(t)) {
                throw new SchedulingConflictException(doctorId, d, t);
            }
        }
        if (dayList.size() >= doc.getMaxPatientsPerDay()) {
            throw new ValidationException("Doctor is fully booked on this day");
        }

        Appointment apt = new Appointment(idGenerator.nextId("APT"), patientId,
                doctorId, d, t, reason, workerId);
        appointmentRepo.add(apt);
        return apt;
    }

    public void reschedule(String id, LocalDate d, LocalTime t) throws HospitalException {
        Validator.validateAppointmentDate(d, t);
        Appointment apt = appointmentRepo.findById(id);
        if (apt == null) {
            throw new RecordNotFoundException("Appointment", id);
        }
        AppointmentStatus status = apt.getStatus();
        if (status != AppointmentStatus.SCHEDULED && status != AppointmentStatus.CONFIRMED) {
            throw new InvalidOperationException("reschedule",
                    "Cannot reschedule a " + status + " appointment");
        }
        Doctor doc = doctorService.findDoctor(apt.getDoctorId());
        if (doc == null) {
            throw new RecordNotFoundException("Doctor", apt.getDoctorId());
        }
        if (!doc.isActive() || !doc.isAvailable(d, t)) {
            throw new ValidationException("Doctor is not available at this time");
        }

        List<Appointment> dayList = new ArrayList<>();
        for (Appointment a : getByDoctor(apt.getDoctorId(), d)) {
            if (a.getStatus() != AppointmentStatus.CANCELLED && !a.getId().equals(apt.getId())) {
                dayList.add(a);
            }
        }
        for (Appointment a : dayList) {
            if (a.getTime().equals(t)) {
                throw new SchedulingConflictException(apt.getDoctorId(), d, t);
            }
        }
        if (dayList.size() >= doc.getMaxPatientsPerDay()) {
            throw new ValidationException("Doctor is fully booked on this day");
        }

        apt.reschedule(d, t);
        appointmentRepo.update(apt);
    }

    public void cancel(String id) throws HospitalException {
        Appointment apt = appointmentRepo.findById(id);
        if (apt == null) {
            throw new RecordNotFoundException("Appointment", id);
        }

        apt.changeStatus(AppointmentStatus.CANCELLED);
        appointmentRepo.update(apt);
    }

    public void changeStatus(String id, AppointmentStatus next) throws HospitalException {
        Appointment apt = appointmentRepo.findById(id);
        if (apt == null) {
            throw new RecordNotFoundException("Appointment", id);
        }
        apt.changeStatus(next);
        appointmentRepo.update(apt);
    }

    public void markNoShow(String id) throws HospitalException {
        Appointment apt = appointmentRepo.findById(id);
        if (apt == null) {
            throw new RecordNotFoundException("Appointment", id);
        }
        apt.changeStatus(AppointmentStatus.NO_SHOW);
        appointmentRepo.update(apt);
    }

    public Appointment findById(String id) {
        Appointment apt = appointmentRepo.findById(id);
        return apt;

    }

    public List<Appointment> getByDoctor(String doctorId, LocalDate d) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : appointmentRepo.findAll()) {
            if (a.getDoctorId().equals(doctorId) && a.getDate().equals(d)) {
                result.add(a);
            }
        }
        result.sort(Comparator.comparing(Appointment::getTime));   // earliest first
        return result;

    }

    public boolean hasFutureAppointments(String doctorId) {
        LocalDateTime now = LocalDateTime.now();

        for (Appointment a : appointmentRepo.findAll()) {
            if (a.getDoctorId().equals(doctorId) && isActive(a.getStatus())
                    && LocalDateTime.of(a.getDate(), a.getTime()).isAfter(now)) {
                return true;
            }
        }
        return false;
    }

    public boolean hasActiveAppointments(String patientId) {
        for (Appointment a : appointmentRepo.findAll()) {
            if (a.getPatientId().equals(patientId) && isActive(a.getStatus())) {
                return true;
            }
        }
        return false;

    }

    private boolean isActive(AppointmentStatus s) {
        return s == AppointmentStatus.SCHEDULED
                || s == AppointmentStatus.CONFIRMED
                || s == AppointmentStatus.CHECKED_IN;
    }

    public List<LocalTime> getAvailableSlots(String doctorId, LocalDate d) {

        Set<LocalTime> taken = new HashSet<>();
        for (Appointment a : getByDoctor(doctorId, d)) {
            if (a.getStatus() != AppointmentStatus.CANCELLED) {
                taken.add(a.getTime());
            }
        }

        List<LocalTime> free = new ArrayList<>();
        LocalTime slot = LocalTime.of(9, 0);
        LocalTime last = LocalTime.of(16, 30);
        while (!slot.isAfter(last)) {
            if (!taken.contains(slot)) {
                free.add(slot);
            }
            slot = slot.plusMinutes(30);
        }
        return free;
    }

    public List<Appointment> getByPatient(String patientId) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : appointmentRepo.findAll()) {
            if (a.getPatientId().equals(patientId)) {
                result.add(a);

            }

        }
        result.sort(Comparator.comparing(Appointment::getDate)
                .thenComparing(Appointment::getTime));
        return result;
    }

    public List<Appointment> getByDate(LocalDate d) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : appointmentRepo.findAll()) {
            if (a.getDate().equals(d)) {
                result.add(a);

            }

        }
        result.sort(Comparator.comparing(Appointment::getTime));
        return result;

    }
}
