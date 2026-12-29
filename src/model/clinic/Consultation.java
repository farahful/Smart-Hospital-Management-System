package model.clinic;

import exception.ValidationException;
import model.Identifiable;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Consultation implements Identifiable {

    private String id;
    private String appointmentId, patientId, doctorId;
    private String symptoms;
    private String diagnosis;
    private String notes;
    private VitalSigns vitals;
    private LocalDateTime startTime, endTime;
    private LocalDate followUpDate;

    public Consultation(String id, String appointmentId, String patientId, String doctorId, LocalDateTime startTime) {
        if (!isValidId(id, "CON")) {
            throw new IllegalArgumentException("Invalid consultation id (expected CON-001): " + id);
        }
        if (appointmentId == null || appointmentId.isBlank()) {
            appointmentId = "";                          // walk-in
        } else if (!isValidId(appointmentId, "APT")) {
            throw new IllegalArgumentException("Invalid appointment id: " + appointmentId);
        }
        if (!isValidId(patientId, "PAT")) {
            throw new IllegalArgumentException("Invalid patient id: " + patientId);
        }
        if (!isValidId(doctorId, "WRK")) {
            throw new IllegalArgumentException("Invalid doctor id: " + doctorId);
        }
        if (startTime == null) {
            throw new IllegalArgumentException("Invalid start time");
        }

        this.id = id;
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.startTime = startTime;
        this.symptoms = "";
        this.diagnosis = "";
        this.notes = "";
    }

    private static boolean isValidId(String id, String prefix) {
        return id != null && id.matches(prefix + "-\\d{3,}");
    }

    public void setSymptoms(String symptoms) {
        if(symptoms==null){
            throw new IllegalArgumentException("Invalid Symptoms");
        }
        this.symptoms = symptoms;
    }

    public void setDiagnosis(String diagnosis) {
         if(diagnosis==null){
            throw new IllegalArgumentException("Invalid Diagnosis");
        }
        this.diagnosis = diagnosis;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public void setVitals(VitalSigns vitals) {
         if(vitals==null){
            throw new IllegalArgumentException("Invalid Vitals");
        }
        this.vitals = vitals;
    }

    public void setFollowUpDate(LocalDate followUpDate) throws ValidationException {
         if(followUpDate==null){
            throw new IllegalArgumentException("Invalid Follow UP Date");
        }
        if (!followUpDate.isAfter(LocalDate.now())) {
        throw new ValidationException("Follow-up date must be after today");
    }
        this.followUpDate = followUpDate;
    }

    public String getId() {
        return id;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public String getNotes() {
        return notes;
    }

    public VitalSigns getVitals() {
        return vitals;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public LocalDate getFollowUpDate() {
        return followUpDate;
    }

  
        @Override
    public String toCsv() {
        return String.join(",", id, appointmentId, patientId, doctorId, symptoms,
                diagnosis, notes,
                vitals == null ? "" : vitals.toCsv(),          // empty until entered (drafts are saved)
                startTime.toString(),
                endTime == null ? "" : endTime.toString(),     // empty while open
                followUpDate == null ? "" : followUpDate.toString());
    }
  

    public static Consultation fromCsv(String line) {
        try {
            String[] p = line.split(",", -1);
            if (p.length != 11) {
                throw new IllegalArgumentException("Bad consultation line: " + line);
            }
            Consultation c = new Consultation(p[0], p[1], p[2], p[3], LocalDateTime.parse(p[8]));

            c.symptoms = p[4];
            c.diagnosis = p[5];
            c.notes = p[6];
            if (!p[7].isEmpty()) {
                c.vitals = VitalSigns.fromCsv(p[7]);
            }
            if (!p[9].isEmpty()) {
                c.endTime = LocalDateTime.parse(p[9]);
            }
            if (!p[10].isEmpty()) {
                c.followUpDate = LocalDate.parse(p[10]);
            }
            return c;
        } catch (Exception e) {
            throw new IllegalArgumentException("Bad consultation line: " + e.getMessage(), e);
        }
    }
    public boolean isFinished(){
        return endTime!=null;
    }
    public void finish() throws ValidationException {
        if (isFinished()) {
        throw new ValidationException( "Consultation is already finished");
    }
        if(symptoms==null|| symptoms.isBlank()){
            throw new ValidationException("Symptoms Can't Be Empty");
        }
        if(diagnosis==null|| diagnosis.isBlank()){
            throw new ValidationException("Diagnosis Can't Be Empty");
        }
        
        endTime=LocalDateTime.now();
    }
}
