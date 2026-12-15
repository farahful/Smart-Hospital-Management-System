package model.staff;

import exception.ValidationException;
import java.time.LocalDate;

// worker subclass for accounting staff who manage bills, discounts and payments
public class Accountant extends Worker {
    public Accountant(String id, String fullName, int age, String gender, String phone, String email, String username,
                      String password, double salary, LocalDate hireDate) throws ValidationException {
        super(id, fullName, age, gender, phone, email, username, password, salary, hireDate);
    }

    @Override
    public Role getRole() {
        return Role.ACCOUNTANT;
    }

    // no subclass specific csv fields
    @Override
    public String extraCsv() {
        return "-";
    }
}
