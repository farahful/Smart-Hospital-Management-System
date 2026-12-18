package model.staff;

import exception.ValidationException;
import java.time.LocalDate;

public class Administrator extends Worker {
    private int accessLevel = 1;
    
    public Administrator(String id,String fullName,int age,String gender,
        String phone,String email,String username,String password,double salary,LocalDate hireDate) throws ValidationException {
            super(id,fullName,age,gender,phone,email,username,password,salary,hireDate);
    }
    
    public Role getRole(){
        return Role.ADMIN;
    }
    
    public String extraCsv(){
        return String.valueOf(this.accessLevel);
    }
}
