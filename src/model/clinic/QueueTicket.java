package model.clinic;

import exception.InvalidOperationException;
import exception.ValidationException;
import model.Identifiable;
import service.clinic.QueueManager;

import java.time.LocalDateTime;

public class QueueTicket implements Identifiable, Comparable<QueueTicket> {

    private String ticketNo;
    private String patientId, doctorId;
    private String appointmentId;
    private Priority priority;
    private LocalDateTime arrivalTime;
    private TicketStatus status;

    public QueueTicket(String ticketNo, String patientId, String doctorId, String appointmentId, Priority priority, LocalDateTime arrivalTime) {

        if (!isValidId(ticketNo, "TKT")) {
            throw new IllegalArgumentException("Invalid Ticket Number: " + ticketNo);
        }
        if (!isValidId(patientId, "PAT")) {
            throw new IllegalArgumentException("Invalid patient id: " + patientId);
        }
        if (!isValidId(doctorId, "WRK")) {
            throw new IllegalArgumentException("Invalid doctor id: " + doctorId);
        }
        if (appointmentId == null || appointmentId.isBlank()) {
            appointmentId = "";
        } else if (!isValidId(appointmentId, "APT")) {
            throw new IllegalArgumentException("Invalid appointment id (expected APT-001): " + appointmentId);
        }
        if (priority == null) {
            throw new IllegalArgumentException("Invalid priority ");
        }
        if (arrivalTime == null) {
            throw new IllegalArgumentException("Invalid arrival time ");
        }

        this.ticketNo = ticketNo;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.appointmentId = appointmentId;
        this.priority = priority;
        this.arrivalTime = arrivalTime;
        this.status = TicketStatus.WAITING;
    }

    private static boolean isValidId(String id, String prefix) {
        return id != null && id.matches(prefix + "-\\d{3,}");
    }

    public String getTicketNo() {
        return ticketNo;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public Priority getPriority() {
        return priority;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void changeStatus(TicketStatus next) throws InvalidOperationException {
        if (!status.canTransitionTo(next)) {
            throw new InvalidOperationException("changeStatus",
                    "Invalid ticket status change: " + status + " -> " + next);
        }
        status = next;
    }

    @Override
    public int compareTo(QueueTicket o) {
        int byPriority = Integer.compare(this.priority.getRank(), o.priority.getRank());
        if (byPriority != 0) {
            return byPriority;
        }
        return this.arrivalTime.compareTo(o.arrivalTime);

    }

    @Override
    public String toCsv() {
        return String.join(",", ticketNo, patientId, doctorId, appointmentId,
                priority.name(), arrivalTime.toString(), status.name());
    }

    public static QueueTicket fromCsv(String line) {
        try {
            String[] p = line.split(",", -1);
            if (p.length != 7) {
                throw new IllegalArgumentException("Bad ticket line: " + line);
            }
            QueueTicket t = new QueueTicket(p[0], p[1], p[2], p[3],
                    Priority.valueOf(p[4]), LocalDateTime.parse(p[5]));
            t.status = TicketStatus.valueOf(p[6]);
            return t;
        } catch (Exception e) {
            throw new IllegalArgumentException("Bad ticket line: " + e.getMessage(), e);
        }
    }

    @Override
    public String getId() {
        return getTicketNo();

    }

    public boolean isWalkIn() {
        return appointmentId.isEmpty();
    }

    public void setPriority(Priority p) throws InvalidOperationException {
        if (p == null) {
            throw new IllegalArgumentException("Invalid priority");
        }
        if (status != TicketStatus.WAITING) {
            throw new InvalidOperationException("setPriority",
                    "Priority can only change while WAITING");
        }
        this.priority = p;
    }

    public void setArrivalTime(LocalDateTime t) {   // used by QueueManager.skip
        if (t == null) {
            throw new IllegalArgumentException("Invalid arrival time");
        }
        this.arrivalTime = t;
    }
}
