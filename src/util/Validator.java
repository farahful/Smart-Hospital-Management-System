package util;

import exception.ValidationException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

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
    }

    public static void validateNonNegative(double v, String fieldName) throws ValidationException {
        if (Double.isNaN(v) || Double.isInfinite(v) || v < 0) {
            throw new ValidationException(fieldName, fieldName + " cannot be negative.");
        }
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
    }
}