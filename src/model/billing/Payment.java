package model.billing;

import exception.HospitalException;
import exception.ValidationException;
import model.Identifiable;
import util.Validator;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

// completed payment transaction recorded against a bill
public class Payment implements Identifiable {
    private static final DateTimeFormatter CSV_DT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
    private static final DateTimeFormatter RECEIPT_DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final String id;
    private final String billId;
    private final double amount;
    private final String methodName;
    private final LocalDateTime dateTime;
    private final String receivedBy;

    public Payment(String id, String billId, double amount, String methodName,
                   LocalDateTime dateTime, String receivedBy) throws ValidationException {
        requireText(id, "Payment ID");
        requireText(billId, "Bill ID");
        requireText(methodName, "Payment method");
        requireText(receivedBy, "Received by");
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new ValidationException("Amount", "Payment amount must be greater than zero.");
        }
        if (dateTime == null) {
            throw new ValidationException("Date/Time", "Payment date and time are required.");
        }
        this.id = id.trim();
        this.billId = billId.trim();
        this.amount = amount;
        this.methodName = methodName.trim();
        this.dateTime = dateTime;
        this.receivedBy = receivedBy.trim();
    }

    @Override
    public String getId() { return id; }
    public String getBillId() { return billId; }
    public double getAmount() { return amount; }
    public String getMethodName() { return methodName; }
    public LocalDateTime getDateTime() { return dateTime; }
    public String getReceivedBy() { return receivedBy; }

    public String getReceiptText() {
        return String.format(Locale.US,
                "========================================%n"
                        + "   SMART HOSPITAL - PAYMENT RECEIPT%n"
                        + "========================================%n"
                        + "Payment ID  : %s%n"
                        + "Bill ID     : %s%n"
                        + "Date / Time : %s%n"
                        + "Method      : %s%n"
                        + "Amount Paid : %.2f EGP%n"
                        + "Received By : %s%n"
                        + "========================================",
                id, billId, dateTime.format(RECEIPT_DT), methodName, amount, receivedBy);
    }

    // format: id,billId,amount,methodName,dateTime,receivedBy
    @Override
    public String toCsv() {
        return String.join(",",
                id,
                billId,
                String.format(Locale.US, "%.2f", amount),
                methodName,
                dateTime.format(CSV_DT),
                receivedBy
        );
    }
    public static Payment fromCsv(String line) {
        try {
            String[] f = line.split(",", -1);
            if (f.length != 6) {
                throw new ValidationException("Expected 6 fields in Payment but found " + f.length);
            }
            double amt = Validator.parseDouble(f[2], "Amount");
            LocalDateTime dt = LocalDateTime.parse(f[4].trim());
            return new Payment(f[0], f[1], amt, f[3], dt, f[5]);
        } catch (HospitalException | DateTimeParseException e) {
            throw new IllegalArgumentException("Bad payment record: " + e.getMessage(), e);
        }
    }

    private static void requireText(String value, String fieldName) throws ValidationException {
        if (value == null || value.trim().isEmpty() || value.contains(",")) {
            throw new ValidationException(fieldName, fieldName + " is required and cannot contain commas.");
        }
    }
}
