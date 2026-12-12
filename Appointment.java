/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.finalproject;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 *
 * @author haysha
 */
public class Appointment implements Identifiable {

    private String id;
    private String patientId, doctorId;
    private LocalDate date;
    private LocalTime time;
    private String reason;
    private AppointmentStatus status;
    private String createdBy;
    private static int count = 0;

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

    public Appointment(String id,String patientId, String doctorId, LocalDate date,
            LocalTime time, String reason, String createdBy) {

        
         if (id == null || !id.matches("APT-\\d{3,}")) {
        throw new IllegalArgumentException("Invalid appointment id (expected APT-001): " + id);
    }
        this.status = AppointmentStatus.SCHEDULED;
        if (!isValidNumericId(patientId)) {
            throw new IllegalArgumentException("Invalid patient id: " + patientId);
        }
        if (!isValidNumericId(doctorId)) {
            throw new IllegalArgumentException("Invalid doctor id: " + doctorId);
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Invalid reason: must not be empty");
        }
        if (!isValidNumericId(createdBy)) {
            throw new IllegalArgumentException("Invalid worker id: " + createdBy);
        }
        Validator.validateAppointmentDate(date, time);
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.id = id;
        this.date = date;
        this.time = time;
        this.reason = reason;
        this.createdBy = createdBy;
    }

    public static boolean isValidNumericId(String id) {
        return id != null && id.matches("\\d+");
    }

    public void changeStatus(AppointmentStatus next) {
        if (!status.canTransitionTo(next)) {
            throw new InvalidOperationException(
                    "Invalid appointment status change: " + status + " -> " + next);
        }
        status = next;

    }

    public void reschedule(LocalDate date, LocalTime time) {
        if (status != AppointmentStatus.CONFIRMED && status != AppointmentStatus.SCHEDULED) {
            throw new InvalidOperationException("Cannot reschedule an appointment that is " + status);

        }
        Validator.validateAppointmentDate(date, time);
        this.date = date;
        this.time = time;
    }

    @Override
    public String toCSV() {
        return String.join(",", id, patientId, doctorId, date.toString(),
                time.toString(), reason, status.name(), createdBy);
    }

 public static Appointment fromCsv(String line) {
    String[] p = line.split(",");
    //split(",") cuts the text at every comma and 
    //gives you an array of pieces.
    if (p.length != 8) {
        throw new ValidationException("Bad appointment line: " + line);
    }
    Appointment a = new Appointment(p[0],p[1], p[2],
            LocalDate.parse(p[3]), LocalTime.parse(p[4]), p[5], p[7]);
                                     
    a.status = AppointmentStatus.valueOf(p[6]);

    int number = Integer.parseInt(p[0].substring(4));  //If the loaded ID's number is higher than count, 
    //count is raised to match
    if (number > count) {
        count = number;                 // new ids continue after the loaded ones
    }
    return a;
}

    public boolean overlaps(Appointment other) {
        return doctorId.equals(other.doctorId)
                && date.equals(other.date)
                && time.equals(other.time)
                && status != AppointmentStatus.CANCELLED
                && other.status != AppointmentStatus.CANCELLED;
    }
}
