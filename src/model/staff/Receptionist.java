package model.staff;

import exception.ValidationException;
import util.Validator;

import java.time.LocalDate;

public class Receptionist extends Worker {
    
    private String deskNumber;

    public Receptionist(String id,String fullName,int age,String gender,
        String phone,String email,String username,String password,double salary,
        LocalDate hireDate,String deskNumber) throws ValidationException {
            super(id,fullName,age,gender,phone,email,username,password,salary,hireDate);
            setDeskNumber(deskNumber);
    }

    public String getDeskNumber(){
        return this.deskNumber;
    }

    public void setDeskNumber(String dn){
        Validator.requireNotEmpty(dn,"Desk Number");
        this.deskNumber = dn.trim();
    }
    
    public Role getRole(){
        return Role.RECEPTIONIST;
    }

    public String extraCsv(){
        return getDeskNumber();
    }
}
