package model.people;

import exception.ValidationException;
import util.Validator;

import java.time.*;
import java.util.*;

public class Patient extends Person {
    
    private String bloodType;  
    private List<String> allergies = new ArrayList<>();
    private List<String> chronicDiseases = new ArrayList<>();
    private String emergencyContact;  
    private String insuranceNo;
    private LocalDate registrationDate; 

    public Patient(String id,String fullName,int age,String gender,String phone,String email,
         String bloodType,String emergencyContact,String insuranceNo,LocalDate registrationDate) throws ValidationException {
            super(id,fullName,age,gender,phone,email);
            setBloodType(bloodType);
            setEmergencyContact(emergencyContact);
            setInsuranceNo(insuranceNo);
            setRegistrationDate(registrationDate);
    }
         
    public String getBloodType(){
        return this.bloodType;
    }
    public List<String> getAllergies(){
        return new ArrayList<>(allergies);
    }
    public List<String> getChronicDiseases(){
         return new ArrayList<>(chronicDiseases); 
    }
    public String getEmergencyContact(){
        return this.emergencyContact;
    }
    public String getInsuranceNo(){
        return this.insuranceNo;
    }
    public LocalDate getRegistrationDate(){
        return this.registrationDate;
    }

    public void setBloodType(String bloodType){
        Validator.validateBloodType(bloodType);
        this.bloodType = bloodType.trim();
    }
    public void setAllergies(List<String> allergies){
        this.allergies = allergies == null ? new ArrayList<>() : new ArrayList<>(allergies);
    }
    public void setChronicDiseases(List<String> chronicDiseases){
        this.chronicDiseases = chronicDiseases == null ? new ArrayList<>() : new ArrayList<>(chronicDiseases);
    }    
    public void setEmergencyContact(String emergencyContact){
        Validator.validatePhone(emergencyContact);
        this.emergencyContact = emergencyContact.trim();
    }
    public void setInsuranceNo(String insuranceNo){
        this.insuranceNo = insuranceNo == null ? "" : insuranceNo.trim();
    }
    public void setRegistrationDate(LocalDate registrationDate) throws ValidationException {
        if(registrationDate == null || registrationDate.isAfter(LocalDate.now())){
            throw new ValidationException("Invalid registration date!");
        }
        this.registrationDate = registrationDate;
    }

    public void addAllergy(String a){
        Validator.requireNotEmpty(a,"Allergy");
        allergies.add(a.trim());
    } 
    
    public void removeAllergy(String a){
        if(a != null){
            allergies.removeIf(allergy -> allergy.equalsIgnoreCase(a.trim()));
        }    
    }
    
    public boolean hasAllergy(String medicineName){
        if(medicineName == null || medicineName.trim().isEmpty()){
            return false;
        }

        for(String allergy : allergies){
            if(allergy.equalsIgnoreCase(medicineName.trim())){
                return true;
            }
        }
        return false;        
    }
    
    public String toCsv(){
        return commonCsv() + "," + bloodType + "," +
            String.join(";",allergies) + "," +
            String.join(";",chronicDiseases) + "," +
            emergencyContact + "," + insuranceNo + "," + registrationDate;
    }  

    public static Patient fromCsv(String line){
        String[] parts = line.split(",",-1);

        if(parts.length != 12){
            throw new IllegalArgumentException("Invalid patient CSV data!");
        }

        try{
            Patient p = new Patient(
                parts[0],
                parts[1],
                Integer.parseInt(parts[2]),
                parts[3],
                parts[4],
                parts[5],
                parts[6],
                parts[9],
                parts[10],
                LocalDate.parse(parts[11])
            );

            if(!parts[7].isEmpty()){
                p.setAllergies(new ArrayList<>(Arrays.asList(parts[7].split(";"))));
            }

            if(!parts[8].isEmpty()){
                p.setChronicDiseases(new ArrayList<>(Arrays.asList(parts[8].split(";"))));
            }

            return p;
        }
        catch(Exception e){
            throw new IllegalArgumentException("Invalid patient CSV data!");
        }
    }
}
