package model.staff;

import exception.ValidationException;
import model.clinic.Consultation;
import model.people.Department;
import util.Validator;

import java.time.*;
import java.util.*;

public class Doctor extends Worker{

    private String specialization;  
    private String departmentId;  
    private double consultationFee;  
    private Set<DayOfWeek> availableDays; 
    private LocalTime workStart; 
    private LocalTime workEnd;  
    private int maxPatientsPerDay; 

    public Doctor(String id,String fullName,int age,String gender,
        String phone,String email,String username,String password,double salary,LocalDate hireDate, 
        String specialization, String departmentId, double consultationFee, Set<DayOfWeek> days, 
        LocalTime workStart, LocalTime workEnd, int maxPatientsPerDay) throws ValidationException {
            super(id,fullName,age,gender,phone,email,username,password,salary,hireDate); 
            setSpecialization(specialization);
            setDepartmentId(departmentId);
            setConsultationFee(consultationFee);
            setAvailableDays(days);
            setWorkStart(workStart);
            setWorkEnd(workEnd);
            setMaxPatientsPerDay(maxPatientsPerDay);
        }

    public String getSpecialization(){
        return this.specialization;
    }    
    public String getDepartmentId(){
        return this.departmentId;
    }
    public double getConsultationFee(){
        return this.consultationFee;
    }
    public Set<DayOfWeek> getAvailableDays(){
        return new HashSet<>(this.availableDays);
    }
    public LocalTime getWorkStart(){
        return this.workStart;
    }
    public LocalTime getWorkEnd(){
        return this.workEnd;
    }
    public int getMaxPatientsPerDay(){
        return this.maxPatientsPerDay;
    }

    public void setSpecialization(String specialization){
        Validator.requireNotEmpty(specialization,"Specialization");
        this.specialization = specialization.trim();
    }    
    public void setDepartmentId(String departmentId){
        Validator.requireNotEmpty(departmentId,"Department ID");
        this.departmentId = departmentId.trim();
    }
    public void setConsultationFee(double fee) throws ValidationException {
        Validator.validateNonNegative(fee,"Consultation fee");
        this.consultationFee = fee;
    }
    public void setAvailableDays(Set<DayOfWeek> days){
        if(days == null || days.isEmpty()){
            throw new IllegalArgumentException("Available days cannot be empty!");
        }
        this.availableDays = new HashSet<>(days);
    }
    public void setWorkStart(LocalTime start){
        if(start == null){
            throw new IllegalArgumentException("Work start cannot be empty!");
        }
        if(this.workEnd != null && !start.isBefore(this.workEnd)){
            throw new IllegalArgumentException("Invalid work start and work end!");
        }
        this.workStart = start;
    }
    public void setWorkEnd(LocalTime end){
        if(end == null){
            throw new IllegalArgumentException("Work start cannot be empty!");
        }
        if(this.workStart != null && !end.isAfter(this.workStart)){
            throw new IllegalArgumentException("Invalid work start and work end!");
        }
        this.workEnd = end;
    }
    public void setMaxPatientsPerDay(int pat){
        if(pat<=0){
            throw new IllegalArgumentException("Invalid max patients per day!");
        }
        this.maxPatientsPerDay = pat;    
    }

    public boolean isAvailable(LocalDate d, LocalTime t){
        return d != null && t != null &&
            availableDays.contains(d.getDayOfWeek()) &&
            !t.isBefore(workStart) && t.isBefore(workEnd);
    }

    public Role getRole(){
        return Role.DOCTOR;
    }
    
    public String extraCsv(){
        StringJoiner days = new StringJoiner("|");

        for(DayOfWeek day : availableDays){
            days.add(day.name());
        }
        return specialization + ";" + departmentId + ";" + consultationFee + ";" +
            days + ";" + workStart + ";" + workEnd + ";" + maxPatientsPerDay;
    }  
}
