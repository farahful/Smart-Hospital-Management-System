package model.clinic;

import exception.InvalidOperationException;
import exception.ValidationException;
import model.Identifiable;
import util.Validator;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment implements Identifiable {

    private String id;
    private String patientId, doctorId;
    private LocalDate date;
    private LocalTime time;
    private String reason;
    private AppointmentStatus status;
    private String createdBy;


    @Override
    public String getId() {
        return id;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getTime() {
        return time;
    }

    public String getReason() {
        return reason;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public String getCreatedBy() {
        return createdBy;
    }

   public Appointment(String id, String patientId, String doctorId, LocalDate date,
        LocalTime time, String reason, String createdBy) throws ValidationException {
    this(id, patientId, doctorId, date, time, reason, createdBy, true);
}

private Appointment(String id, String patientId, String doctorId, LocalDate date,
        LocalTime time, String reason, String createdBy, boolean checkDate) throws ValidationException {
    if (id == null || !id.matches("APT-\\d{3,}")) {
        throw new IllegalArgumentException("Invalid appointment id (expected APT-001): " + id);
    }
    if (!isValidId(patientId, "PAT")) {
        throw new IllegalArgumentException("Invalid patient id: " + patientId);
    }
    if (!isValidId(doctorId, "WRK")) {
        throw new IllegalArgumentException("Invalid doctor id: " + doctorId);
    }
    if (reason == null || reason.isBlank()) {
        throw new IllegalArgumentException("Invalid reason: must not be empty");
    }
    if (!isValidId(createdBy, "WRK")) {
        throw new IllegalArgumentException("Invalid worker id: " + createdBy);
    }
    if (checkDate) {
        Validator.validateAppointmentDate(date, time);
    }
    this.status = AppointmentStatus.SCHEDULED;
    this.id = id;
    this.patientId = patientId;
    this.doctorId = doctorId;
    this.date = date;
    this.time = time;
    this.reason = reason;
    this.createdBy = createdBy;
}

    private static boolean isValidId(String id, String prefix) {
    return id != null && id.matches(prefix + "-\\d{3,}");
}

    public void changeStatus(AppointmentStatus next) throws InvalidOperationException {
        if (!status.canTransitionTo(next)) {
            throw new InvalidOperationException("changeStatus",
        "Invalid appointment status change: " + status + " -> " + next);
        }
        status = next;

    }

    public void reschedule(LocalDate date, LocalTime time) throws InvalidOperationException, ValidationException {
        if (status != AppointmentStatus.CONFIRMED && status != AppointmentStatus.SCHEDULED) {
            throw new InvalidOperationException("reschedule","Cannot reschedule an appointment that is " + status);

        }
        Validator.validateAppointmentDate(date, time);
        this.date = date;
        this.time = time;
    }

    @Override
    public String toCsv() {
        return String.join(",", id, patientId, doctorId, date.toString(),
                time.toString(), reason, status.name(), createdBy);
    }

 public static Appointment fromCsv(String line) {
    try {
        String[] p = line.split(",");
        if (p.length != 8) {
            throw new IllegalArgumentException("Bad appointment line: " + line);
        }
        Appointment a = new Appointment(p[0],p[1], p[2],
                LocalDate.parse(p[3]), LocalTime.parse(p[4]), p[5], p[7],false);

        a.status = AppointmentStatus.valueOf(p[6]);
        return a;
    } catch (Exception e) {
        throw new IllegalArgumentException("Bad appointment line: " + e.getMessage(), e);
    }
}

    public boolean overlaps(Appointment other) {
        return doctorId.equals(other.doctorId)
                && date.equals(other.date)
                && time.equals(other.time)
                && status != AppointmentStatus.CANCELLED
                && other.status != AppointmentStatus.CANCELLED;
    }
}
