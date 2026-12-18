package service.clinic;

import exception.HospitalException;
import model.clinic.Appointment;
import model.clinic.Consultation;
import model.people.Patient;
import service.people.PatientService;

import java.util.ArrayList;
import java.util.List;

public class PatientDirectory {

    private final PatientService patientService;
    private final AppointmentService appointmentService;
    private final ConsultationService consultationService;

    public PatientDirectory(PatientService patientService, AppointmentService appointmentService, ConsultationService consultationService) throws HospitalException {
        if (patientService == null || consultationService == null || appointmentService == null) {
            throw new IllegalArgumentException("Check In Service dependencies must not be null");
        }

        this.patientService = patientService;
        this.appointmentService = appointmentService;
        this.consultationService = consultationService;
    }

    public List<Patient> searchByName(String text) {
        String key = text == null ? "" : text.trim().toLowerCase();
        List<Patient> result = new ArrayList<>();
        for (Patient patient : patientService.getAll()) {
            if (patient.getFullName().toLowerCase().contains(key)) {
                result.add(patient);
            }
        }
        return result;

    }

    public List<Patient> searchById(String id) {
        String key = id == null ? "" : id.trim().toLowerCase();
        List<Patient> result = new ArrayList<>();
        for (Patient patient : patientService.getAll()) {
            if (patient.getId().toLowerCase().contains(key)) {
                result.add(patient);
            }
        }
        return result;

    }

    public List<Patient> searchByPhone(String phone) {
        String key = phone == null ? "" : phone.trim();
        List<Patient> result = new ArrayList<>();
        for (Patient patient : patientService.getAll()) {
            if (patient.getPhone().contains(key)) {
                result.add(patient);
            }
        }
        return result;

    }

    public List<Patient> filterByBloodType(String type) {
        String key = type == null ? "" : type.trim();
        List<Patient> result = new ArrayList<>();
        for (Patient patient : patientService.getAll()) {
            if (patient.getBloodType().equalsIgnoreCase(key)) {
                result.add(patient);
            }
        }
        return result;
    }

    public List<Patient> filterByAgeRange(int min, int max) {
        List<Patient> result = new ArrayList<>();
        for (Patient patient : patientService.getAll()) {
            if (patient.getAge() >= min && patient.getAge() <= max) {
                result.add(patient);
            }
        }
        return result;
    }

    public List<Patient> sortBy(List<Patient> list, String field) {
        List<Patient> sorted = new ArrayList<>(list);

        sorted.sort((p1, p2) -> compare(p1, p2, field));

        return sorted;
    }

    public List<Consultation> getVisitHistory(String patientId) {
        return consultationService.getHistory(patientId);

    }

    public List<Appointment> getAppointments(String patientId) {
        return appointmentService.getByPatient(patientId);

    }
    private int compare(Patient p1, Patient p2, String field) {
    String key = field == null ? "" : field.trim().toLowerCase();
    switch (key) {
        case "name":
            return p1.getFullName().compareToIgnoreCase(p2.getFullName());
        case "age":
            return Integer.compare(p1.getAge(), p2.getAge());
        case "registrationdate":
            return p1.getRegistrationDate().compareTo(p2.getRegistrationDate());
        default:
            throw new IllegalArgumentException("Unknown sort field: " + field);
    }
}

   
}
