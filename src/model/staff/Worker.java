package model.staff;
import java.time.LocalDate;

public abstract class Worker extends Person{

    private String username;
    private String password;
    private double salary;
    private LocalDate hireDate;
    private boolean active;

    public Worker(String id,String fullName,int age,String gender,
        String phone,String email,String username,String password,double salary,LocalDate hireDate){
        super(id,fullName,age,gender,phone,email);

        Validator.validateCredentials(username,password);
        if(username.length() < 4 || username.length() > 20 ||
        username.contains(" ") || username.contains(",")){
            throw new IllegalArgumentException("Invalid username!");
        }

        if(password.length() < 6 || password.contains(",")){
            throw new IllegalArgumentException("Invalid password!");
        }
        Validator.validateNonNegative(salary, "Salary");
        if(hireDate == null || hireDate.isAfter(LocalDate.now())){
            throw new IllegalArgumentException("Invalid hire date!");
        }
        
        this.username = username;
        this.password = password;
        this.salary = salary;
        this.hireDate = hireDate;
        this.active = true;
    }

    public String getUsername(){
        return this.username;
    }
    private String getPassword(){
        return this.password;
    }
    public double getSalary(){
        return this.salary;
    }
    public LocalDate getHireDate(){
        return this.hireDate;
    }
    public boolean isActive(){
        return this.active;
    }

    public void setSalary(double salary){
        Validator.validateNonNegative(salary, "Salary");
        this.salary = salary;
    } 
    public void setActive(boolean active){
        this.active = active;
    }

    public abstract Role getRole();
    public abstract String extraCsv();

    public boolean checkPassword(String pw){
        return pw != null && !pw.trim().isEmpty() && pw.length() >= 6 && !pw.contains(",");
    }

    public void changePassword(String oldPw, String newPw){
        if(oldPw == null||oldPw.trim().isEmpty()||!oldPw.equals(getPassword())){
            throw new IllegalArgumentException("Wrong old password!");
        }
        if(!checkPassword(newPw)){
            throw new IllegalArgumentException("Invalid new password!");
        }
        this.password = newPw;
    }
   
    public String toCsv(){
        return getRole() + "," + commonCsv() + "," + username + "," + password + "," +
        salary + "," + hireDate + "," + active + "," + extraCsv();
    }
   
    public static Worker fromCsv(String line){
        return WorkerFactory.fromCsvLine(line);
    }  
}