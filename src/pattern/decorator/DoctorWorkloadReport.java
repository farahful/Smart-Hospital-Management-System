package pattern.decorator;

import exception.ValidationException;
import model.clinic.Consultation;
import model.staff.Doctor;
import service.clinic.ConsultationService;
import service.people.DoctorService;
import util.Validator;

import java.time.Duration;
import java.time.LocalDate;

public class DoctorWorkloadReport implements IReport {

    private final ConsultationService consultationService;
    private final DoctorService doctorService;

    public DoctorWorkloadReport(ConsultationService cs, DoctorService ds) {
        this.consultationService = cs;
        this.doctorService = ds;
    }

    @Override
    public String getTitle() {
        return "Doctor Workload";
    }

    @Override
    public String generate(LocalDate from, LocalDate to) throws ValidationException {
        Validator.validateDateRange(from, to);
        StringBuilder text = new StringBuilder();
        for (Doctor doctor : doctorService.getAllDoctors()) {
            int total = 0;
            int finished = 0;
            long minutes = 0;
            for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
                for (Consultation c : consultationService.getByDoctor(doctor.getId(), d)) {
                    total++;
                    if (c.isFinished()) {
                        finished++;
                        minutes += Duration.between(c.getStartTime(), c.getEndTime()).toMinutes();
                    }
                }
            }
            if (total > 0) {
                text.append(doctor.getFullName()).append(": ").append(total)
                        .append(" consultations, average ")
                        .append(finished == 0 ? 0 : minutes / finished).append(" minutes\n");
            }
        }
        return text.length() == 0 ? "No data for this period" : text.toString();
    }
}
