package pattern.decorator;

import exception.ValidationException;
import model.clinic.Appointment;
import model.clinic.AppointmentStatus;
import model.people.Patient;
import service.clinic.AppointmentService;
import service.people.PatientService;
import util.Validator;

import java.util.EnumMap;
import java.util.Map;
import java.time.LocalDate;

public class DailyPatientReport implements IReport {

    private final PatientService patientService;
    private final AppointmentService appointmentService;

    public DailyPatientReport(PatientService ps, AppointmentService as) {
        this.patientService = ps;
        this.appointmentService = as;
    }

    @Override
    public String getTitle() {
        return "Patients and Appointments";
    }

    @Override
    public String generate(LocalDate from, LocalDate to) throws ValidationException {
        Validator.validateDateRange(from, to);
        int newPatients = 0;
        for (Patient p : patientService.getAll()) {
            LocalDate d = p.getRegistrationDate();
            if (!d.isBefore(from) && !d.isAfter(to)) {
                newPatients++;
            }
        }
        Map<AppointmentStatus, Integer> counts = new EnumMap<>(AppointmentStatus.class);
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            for (Appointment a : appointmentService.getByDate(d)) {
                counts.merge(a.getStatus(), 1, Integer::sum);
            }
        }
        if (newPatients == 0 && counts.isEmpty()) {
            return "No data for this period";
        }
        StringBuilder text = new StringBuilder("New patients: " + newPatients + "\n");
        counts.forEach((status, n) -> {
            if (status != AppointmentStatus.NO_SHOW) {
                text.append(status).append(": ").append(n).append('\n');
            }
        });        
        text.append("No-shows: ").append(counts.getOrDefault(AppointmentStatus.NO_SHOW, 0));
        return text.toString();
    }
}
