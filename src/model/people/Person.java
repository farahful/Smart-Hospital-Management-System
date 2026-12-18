package model.people;

import model.Identifiable;
import util.Validator;


public abstract class Person implements Identifiable {
    
    private String id;
    private String fullName;
    private String gender;
    private String phone;
    private String email; 
    private int age;

    public Person(String id,String fullName,int age,String gender,String phone,String email){
        
        this.id = id;
        Validator.validateName(fullName);
        Validator.validateAge(age);
        Validator.validateGender(gender);
        Validator.validatePhone(phone);
        Validator.validateEmail(email);
        this.fullName = fullName;
        this.age = age;
        this.gender = gender;
        this.phone = phone;
        this.email = email;
    
    }

    public String getId(){
        return this.id;
    }
    public String getFullName(){
        return this.fullName;
    }
    public String getGender(){
        return this.gender;
    }
    public String getPhone(){
        return this.phone;
    }
    public String getEmail(){
        return this.email;
    }
    public int getAge(){
        return this.age;
    }

    public void setFullName(String name){
        Validator.validateName(name);
        this.fullName = name;
    }
    public void setGender(String gender){
        Validator.validateGender(gender);
        this.gender = gender;
    }
    public void setPhone(String phone){
        Validator.validatePhone(phone);
        this.phone = phone;
    }
    public void setEmail(String email){
        Validator.validateEmail(email);
        this.email = email;
    }
    public void setAge(int age){
        Validator.validateAge(age);
        this.age = age;
    }
  
    public abstract String toCsv();
    protected String commonCsv(){
        return this.id+","+this.fullName+","+this.age+","+this.gender+","+this.phone+","+this.email;
    }  
    public String toString(){
        return this.fullName+" ("+this.id+")";
    }
}
