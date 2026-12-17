package util;
import java.util.*;

public class Validator {

    public static void requireNotEmpty(String value , String fieldName){
        if(value == null || value.trim().isEmpty() || value.contains(",")){
            throw new IllegalArgumentException("Invalid " + fieldName + "!");
        }      
    }
    
    public static void validatePhone(String phone){
        if(phone == null||phone.trim().isEmpty()||!phone.matches("01[0-9]{9}")){
            throw new IllegalArgumentException("Invalid phone number!");    
        }
    }
    
    public static void validateEmail(String email){
        if(email == null||email.trim().isEmpty()||!email.matches("[a-zA-Z0-9._]+@[a-zA-Z]+\\.[a-zA-Z]{2,}")){
            throw new IllegalArgumentException("Invalid email!");
        }
    }
   
    public static void validatePerson(String name, int age, String gender, String phone, String email){
        validatePhone(phone);
        validateEmail(email);
        validateAge(age);
        validateName(name);
        validateGender(gender);
    }   

    public static void validateGender(String gender){
        if(gender == null||gender.trim().isEmpty()||(!gender.equals("Male")&&!gender.equals("Female"))){
            throw new IllegalArgumentException("Invalid gender!");
        }
    }

    public static void validateAge(int age){
        if(age>=100||age<0){
            throw new IllegalArgumentException("Invalid age!");
        }
    }
    
    public static void validateName(String name){
        if(name==null||name.trim().isEmpty()||!name.matches("[a-zA-Z ]+")){
            throw new IllegalArgumentException("Invalid name!");
        }
    }

    public static void validateBloodType(String t){
        if(t==null||!t.matches("(A|B|AB|O)[+-]")){
               throw new IllegalArgumentException("Invalid blood type!"); 
        }
    }
 
    public static void validateCredentials(String user, String pass){
        requireNotEmpty(user, "Username");
        requireNotEmpty(pass, "Password");
    }    

    public static void validateNewWorker(Map<String,String> data){

        if(data == null){
            throw new IllegalArgumentException("Invalid worker data!");
        }

        requireNotEmpty(data.get("username"), "Username");
        requireNotEmpty(data.get("password"), "Password");
        requireNotEmpty(data.get("salary"), "Salary");
        requireNotEmpty(data.get("hire date"), "Hire date");
        double salary = parseDouble(data.get("salary"), "Salary");
        validateNonNegative(salary, "Salary");
        parseDate(data.get("hire date"), "Hire date");
    }

    public static void validateDepartmentName(String name, List<Department> all){

        requireNotEmpty(name, "Department name");

        if(all == null){
            throw new IllegalArgumentException("Invalid department list!");
        }
        if(!name.matches("[a-zA-Z ]+")){
            throw new IllegalArgumentException("Invalid department name!");
        }

        for(Department d : all){
            if(d.getName().equalsIgnoreCase(name.trim())){
                throw new IllegalArgumentException("Department already exists!");
            }
        }
    }
}