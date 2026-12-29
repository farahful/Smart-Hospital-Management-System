package exception;

import model.staff.Doctor;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 *
 * @author haysha
 */
public class SchedulingConflictException extends HospitalException {

    private final String doctorId;
    private final LocalDate date;
    private final LocalTime time;

    public SchedulingConflictException(String doctorId, LocalDate date, LocalTime time) {
        super("Doctor " + doctorId + " is already booked on " + date + " at " + time
        );

        this.doctorId = doctorId;
        this.date = date;
        this.time = time;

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

}
