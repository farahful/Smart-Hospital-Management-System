package model.billing;

import exception.HospitalException;
import exception.InvalidOperationException;
import exception.ValidationException;
import model.Identifiable;
import util.Validator;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

// patient invoice tied to a single consultation (total = sum of items - discount)
public class Bill implements Identifiable {
    private final String id;
    private final String patientId;
    private final String consultationId;
    private final List<BillItem> items = new ArrayList<>();
    private double discount;
    private double paidAmount;
    private PaymentStatus status = PaymentStatus.UNPAID;
    private final LocalDate date;

    public Bill(String id, String patientId, String consultationId, LocalDate date) throws ValidationException {
        requireText(id, "Bill ID");
        requireText(patientId, "Patient ID");
        requireText(consultationId, "Consultation ID");
        if (date == null) {
            throw new ValidationException("Date", "Bill date is required.");
        }
        this.id = id.trim();
        this.patientId = patientId.trim();
        this.consultationId = consultationId.trim();
        this.date = date;
    }

    @Override
    public String getId() { return id; }
    public String getPatientId() { return patientId; }
    public String getConsultationId() { return consultationId; }
    public List<BillItem> getItems() { return Collections.unmodifiableList(items); }
    public double getDiscount() { return discount; }
    public double getPaidAmount() { return paidAmount; }
    public PaymentStatus getStatus() { return status; }
    public LocalDate getDate() { return date; }

    public void addItem(BillItem item) throws ValidationException, InvalidOperationException {
        if(getStatus().isFinal()) {
            throw new InvalidOperationException("addItem", "Cannot add items to a " + status.getLabel().toLowerCase() + " bill.");
        }
        if(item == null) {
            throw new ValidationException("Item", "Bill item is required.");
        }
        items.add(item);
    }

    public double getSubtotal() {
        double sum = 0.0;
        for (BillItem item : items) {
            sum += item.getSubtotal();
        }
        return sum;
    }
    public double getTotal() {
        return Math.max(0.0, getSubtotal() - discount);
    }
    public double getBalance() {
        return Math.max(0.0, getTotal() - paidAmount);
    }

    public void applyDiscount(double amount) throws ValidationException, InvalidOperationException {
        if (status.isFinal()) {
            throw new InvalidOperationException("applyDiscount", "Cannot apply a discount to a " + status.getLabel().toLowerCase() + " bill.");
        }
        Validator.validateNonNegative(amount, "Discount");
        double subtotal = getSubtotal();
        if (amount > subtotal + 0.0001) {
            throw new ValidationException("Discount", "Discount cannot exceed the bill subtotal.");
        }
        // prevent a discount from dropping the bill total below what was already paid
        if (subtotal - amount < paidAmount - 0.0001) {
            throw new ValidationException("Discount", "Discount cannot reduce total below the amount already paid.");
        }
        this.discount = amount;
        if (getBalance() <= 0.0001 && paidAmount > 0) {
            this.paidAmount = getTotal();
            this.status = PaymentStatus.PAID;
        }
    }

    public void addPayment(double amount) throws ValidationException, InvalidOperationException {
        if (status.isFinal()) {
            throw new InvalidOperationException("addPayment", "Cannot pay a " + status.getLabel().toLowerCase() + " bill.");
        }
        Validator.validateAmount(amount, getBalance());

        paidAmount += amount;
        PaymentStatus next = (getTotal() - paidAmount <= 0.0001) ? PaymentStatus.PAID : PaymentStatus.PARTIALLY_PAID;
        if (next == PaymentStatus.PAID) {
            paidAmount = getTotal(); // clamp tiny floating point remainder to exact total
        }
        if (next != status && !status.canTransitionTo(next)) {
            throw new InvalidOperationException("addPayment", "Invalid bill status transition: " + status + " -> " + next);
        }
        status = next;
    }

    public void cancel() throws InvalidOperationException {
        if (paidAmount > 0) {
            throw new InvalidOperationException("cancelBill", "Cannot cancel a bill that already has payments.");
        }
        if (!status.canTransitionTo(PaymentStatus.CANCELLED)) {
            throw new InvalidOperationException("cancelBill", "Cannot cancel a " + status.getLabel().toLowerCase() + " bill.");
        }
        status = PaymentStatus.CANCELLED;
    }
    public boolean isPaid() {
        return status == PaymentStatus.PAID;
    }

    // format: id,patientId,consultationId,discount,paidAmount,status,date,items
    @Override
    public String toCsv() {
        List<String> encodedItems = new ArrayList<>();
        for (BillItem item : items) {
            encodedItems.add(item.toCsv());
        }
        return String.join(",",
                id,
                patientId,
                consultationId,
                String.format(Locale.US, "%.2f", discount),
                String.format(Locale.US, "%.2f", paidAmount),
                status.name(),
                date.toString(),
                String.join(";", encodedItems)
        );
    }

    public static Bill fromCsv(String line) {
        try {
            // -1 preserves trailing empty fields (i.e. a bill with no items yet)
            String[] f = line.split(",", -1);
            if (f.length != 8) {
                throw new ValidationException("Expected 8 fields in Bill but found " + f.length);
            }
            Bill bill = new Bill(f[0], f[1], f[2], Validator.parseDate(f[6], "Bill date"));
            if (!f[7].trim().isEmpty()) {
                for (String token: f[7].split(";")) {
                    bill.items.add(BillItem.fromCsv(token));
                }
            }
            bill.discount = Validator.parseDouble(f[3], "Discount");
            bill.paidAmount = Validator.parseDouble(f[4], "Paid amount");
            bill.status = PaymentStatus.valueOf(f[5].trim());
            return bill;
        } catch (HospitalException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Bad bill record: " + e.getMessage(), e);
        }
    }

    private static void requireText(String value, String fieldName) throws ValidationException {
        if (value == null || value.trim().isEmpty() || value.contains(",")) {
            throw new ValidationException(fieldName, fieldName + " is required and cannot contain commas.");
        }
    }
}
