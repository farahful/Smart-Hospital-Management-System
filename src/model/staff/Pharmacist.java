import java.time.LocalDate;
import java.time.LocalDate;

import exception.ValidationException;
import util.Validator;

// Class for the pharmacist
public class Pharmacist extends Worker {

    // Variables
    private String licenseNo;
    
    // Constructor
    public Pharmacist(String id, String fullName, int age, String gender, 
            String phone, String email, String username, 
            String password, double salary, LocalDate hireDate, String licenseNo) throws ValidationException
    {
        super(id, fullName, age, gender, phone, 
                email, username, password, salary, hireDate);
        this.licenseNo = checkLicense(licenseNo);
        
    }
    
    //Getters
    public String getLicenseNo(){ return this.licenseNo;}
    
    // Setters
    public void setLicenseNo(String licenseNo) throws ValidationException {
        this.licenseNo = checkLicense(licenseNo);
    }
    
    @Override
    public Role getRole() {
        return Role.PHARMACIST;
    }

    @Override
    public String extraCsv() {
        return licenseNo;
    }

    private static String checkLicense(String value) throws ValidationException {
        Validator.requireNotEmpty(value, "License number");
        return value.trim();
    }
    
}

