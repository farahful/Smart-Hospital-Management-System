package util;

import exception.ValidationException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

public final class Validator {
    private Validator() {}

    // === [FA] Core Parsers & Billing ===
    public static int parseInt(String text, String fieldName) throws ValidationException {
        // TODO [FA]
        return 0;
    }

    public static double parseDouble(String text, String fieldName) throws ValidationException {
        // TODO [FA]
        return 0.0;
    }

    public static LocalDate parseDate(String text, String fieldName) throws ValidationException {
        // TODO [FA]
        return null;
    }

    public static LocalTime parseTime(String text, String fieldName) throws ValidationException {
        // TODO [FA]
        return null;
    }

    public static void validateNonNegative(double v, String fieldName) throws ValidationException {
        // TODO [FA]
    }

    public static void validateAmount(double amount, double balance) throws ValidationException {
        // TODO [FA]
    }

    // === [A] People, Staff & Departments ===
    public static void requireNotEmpty(String value, String fieldName) throws ValidationException {
        // TODO [A]
    }

    public static void validatePerson(String name, int age, String gender, String phone, String email) throws ValidationException {
        // TODO [A]
    }

    public static void validatePhone(String phone) throws ValidationException {
        // TODO [A]
    }

    public static void validateEmail(String email) throws ValidationException {
        // TODO [A]
    }

    public static void validateBloodType(String t) throws ValidationException {
        // TODO [A]
    }

    public static void validateCredentials(String user, String pass) throws ValidationException {
        // TODO [A]
    }

    public static void validateNewWorker(Map<String, String> data) throws ValidationException {
        // TODO [A]
    }

    public static void validateDepartmentName(String name, List<?> all) throws ValidationException {
        // TODO [A]
    }

    // === [N] Clinic, Appointments & Vitals ===
    public static void validateAppointmentDate(LocalDate d, LocalTime t) throws ValidationException {
        // TODO [N]
    }

    public static void validateVitals(double temp, int sys, int dia, int hr, double w, double h) throws ValidationException {
        // TODO [N]
    }

    public static void validateSelection(int selectedRow) throws ValidationException {
        // TODO [N]
    }

    // === [FE] Pharmacy, Prescriptions & Reports ===
    public static void validateMedicine(String name, double price, int qty, int reorder, LocalDate expiry) throws ValidationException {
        // TODO [FE]
    }

    public static void validateDateRange(LocalDate from, LocalDate to) throws ValidationException {
        // TODO [FE]
    }

    public static void validateDosage(String dosage, String frequency, int days, int quantity) throws ValidationException {
        // TODO [FE]
    }
}