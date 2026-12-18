package model;

import java.util.Objects;
import exception.ValidationException;
import util.Validator;
public class Department implements Identifiable {

    private String id;  
    private String name;  
    private String location;  
    private String headDoctorId;  

    public Department(String id, String name, String location, String headDoctorId){
        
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
        Validator.requireNotEmpty(id,"Head doctor id");

        this.headDoctorId = id;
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

    public static Department fromCsv(String line)throws ValidationException{
        
        if(line == null || line.trim().isEmpty()){
            throw new ValidationException("Invalid department data");
        }

        String[] parts = line.split(",", -1);

        if(parts.length != 4){
            throw new ValidationException("Invalid department data");
        }

        return new Department(parts[0],parts[1],parts[2],parts[3].isEmpty() ? null : parts[3]);        
    }

    public String toString(){
        return name;
    } 
}
