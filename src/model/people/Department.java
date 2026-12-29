package model.people;

import exception.ValidationException;
import model.Identifiable;
import util.Validator;

import java.util.Objects;

public class Department implements Identifiable {

    private String id;  
    private String name;  
    private String location;  
    private String headDoctorId;  

    public Department(String id, String name, String location, String headDoctorId){
        Validator.requireNotEmpty(id, "Department ID");
        this.id = id.trim();
        setName(name);
        setLocation(location);
        setHeadDoctorId(headDoctorId);
    }
    public String getId(){
        return this.id;
    }
    public String getName(){
        return this.name;
    }
    public String getLocation(){
        return this.location;
    }
    public String getHeadDoctorId(){
        return this.headDoctorId;
    }
   
    public void setName(String name){
        Validator.requireNotEmpty(name,"Name");
        Validator.validateName(name);
        this.name = name;
    }
    public void setLocation(String location){
        Validator.requireNotEmpty(location , "Location");
        this.location = location;
    }
    public void setHeadDoctorId(String id){
        if (id == null || id.trim().isEmpty()) {
            this.headDoctorId = "";
            return;
        }
        Validator.requireNotEmpty(id, "Head doctor id");
        this.headDoctorId = id.trim();
    }

    public boolean equals(Object o){
        
        if(this == o){
            return true;
        }

        if(!(o instanceof Department)){
            return false;
        }

        Department d = (Department) o;

        return id.equals(d.id);
    }
    
    public int hashCode(){
        return Objects.hash(id);
    }

    public String toCsv(){
        return id + "," + name + "," + location + "," +(headDoctorId == null ? "" : headDoctorId);
    }  

    public static Department fromCsv(String line) {
        try {
            if (line == null || line.trim().isEmpty()) {
                throw new ValidationException("Invalid department data");
            }

            String[] parts = line.split(",", -1);

            if (parts.length != 4) {
                throw new ValidationException("Invalid department data");
            }

            return new Department(parts[0], parts[1], parts[2], parts[3].isEmpty() ? null : parts[3]);
        } catch (ValidationException e) {
            throw new IllegalArgumentException(e.getMessage(), e);
        }
    }

    public String toString(){
        return name;
    } 
}
