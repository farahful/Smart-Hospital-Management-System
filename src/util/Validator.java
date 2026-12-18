package util;

import exception.ValidationException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public final class Validator {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private Validator() {}

    public static int parseInt(String text, String fieldName) throws ValidationException {
        if (text == null || text.trim().isEmpty()) {
            throw new ValidationException(fieldName, fieldName + " is required.");
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName, fieldName + " must be a whole number.");
        }
    }

    public static double parseDouble(String text, String fieldName) throws ValidationException {
        if (text == null || text.trim().isEmpty()) {
            throw new ValidationException(fieldName, fieldName + " is required.");
        }
        try {
            double value = Double.parseDouble(text.trim());
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new ValidationException(fieldName, fieldName + " must be a valid number.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName, fieldName + " must be a valid number.");
        }
    public static void requireNotEmpty(String value , String fieldName){
        if(value == null || value.trim().isEmpty() || value.contains(",")){
            throw new IllegalArgumentException("Invalid " + fieldName + "!");
        }
    }

    public static LocalDate parseDate(String text, String fieldName) throws ValidationException {
        if (text == null || text.trim().isEmpty()) {
            throw new ValidationException(fieldName, fieldName + " is required.");
        }
        try {
            return LocalDate.parse(text.trim(), DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new ValidationException(fieldName, fieldName + " must use format yyyy-MM-dd (e.g. 2026-12-20).");
        }
    }

    public static LocalTime parseTime(String text, String fieldName) throws ValidationException {
        if (text == null || text.trim().isEmpty()) {
            throw new ValidationException(fieldName, fieldName + " is required.");
        }
        try {
            return LocalTime.parse(text.trim(), TIME_FORMAT);
        } catch (DateTimeParseException e) {
            throw new ValidationException(fieldName, fieldName + " must use format HH:mm (e.g. 09:30).");
        }

    public static void validatePhone(String phone){
        if(phone == null||phone.trim().isEmpty()||!phone.matches("01[0-9]{9}")){
            throw new IllegalArgumentException("Invalid phone number!");
        }
public class Validator{
public static void validateMedicine(String name, double price, int qty, int reorder, LocalDate expiry)
        throws ValidationException {
    requireNotEmpty(name, "Medicine name");
    validateNonNegative(price, "Price");
    if (qty < 0) {
        throw new ValidationException("Quantity cannot be negative");
    }

    public static void validateNonNegative(double v, String fieldName) throws ValidationException {
        if (Double.isNaN(v) || Double.isInfinite(v) || v < 0) {
            throw new ValidationException(fieldName, fieldName + " cannot be negative.");
        }
    if (reorder < 0) {
        throw new ValidationException("Reorder level cannot be negative");
    }

    public static void validateAmount(double amount, double balance) throws ValidationException {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new ValidationException("Amount", "Payment amount must be greater than zero.");
        }
        // small tolerance prevents floating point rounding from rejecting an exact balance payment
        if (amount > balance + 0.0001) {
            throw new ValidationException("Amount",
                    String.format("Payment amount (%.2f) exceeds remaining balance (%.2f).", amount, balance));
        }
    if (expiry == null) {
        throw new ValidationException("Expiry date is required");
    }

    public static void validateEmail(String email){
        if(email == null||email.trim().isEmpty()||!email.matches("[a-zA-Z0-9._]+@[a-zA-Z]+\\.[a-zA-Z]{2,}")){
            throw new IllegalArgumentException("Invalid email!");
        }
    if (!expiry.isAfter(LocalDate.now())) {
        throw new ValidationException("Expired medicine cannot be added: the expiry date must be after today");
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
}

        if(all == null){
            throw new IllegalArgumentException("Invalid department list!");
        }
        if(!name.matches("[a-zA-Z ]+")){
            throw new IllegalArgumentException("Invalid department name!");
        }
public static void validateDateRange(LocalDate from, LocalDate to) throws ValidationException {
    if (from == null || to == null) {
        throw new ValidationException("Both dates are required");
    }
    if (from.isAfter(to)) {
        throw new ValidationException("The From date must not be after the To date");
    }
}

        for(Department d : all){
            if(d.getName().equalsIgnoreCase(name.trim())){
                throw new IllegalArgumentException("Department already exists!");
            }
        }
public static void validateDosage(String dosage, String frequency, int days, int quantity)
        throws ValidationException {
    requireNotEmpty(dosage, "Dosage");
    requireNotEmpty(frequency, "Frequency");
    if (days <= 0) {
        throw new ValidationException("Duration must be at least 1 day");
    }
    if (quantity <= 0) {
        throw new ValidationException("Quantity must be greater than zero");
    }
}
}