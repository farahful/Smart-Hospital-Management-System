package pattern.payment;

import exception.PaymentException;
import exception.ValidationException;
import model.billing.Bill;
import model.billing.Payment;
import java.time.LocalDateTime;

// strategy implementation for insurance payments capped by policy coverage percentage
public class InsurancePayment implements IPaymentStrategy {
    private final String insuranceNo;
    private final double coveragePercent;

    public InsurancePayment(String insuranceNo, double coveragePercent) throws ValidationException {
        if (insuranceNo == null || insuranceNo.trim().isEmpty() || insuranceNo.contains(",")) {
            throw new ValidationException("Insurance No", "Insurance number is required and cannot contain commas.");
        }
        if (Double.isNaN(coveragePercent) || coveragePercent < 0 || coveragePercent > 100) {
            throw new ValidationException("Coverage", "Coverage percentage must be between 0 and 100.");
        }
        this.insuranceNo = insuranceNo.trim();
        this.coveragePercent = coveragePercent;
    }

    public String getInsuranceNo() { return insuranceNo; }
    public double getCoveragePercent() { return coveragePercent; }

    public double getCoveredAmount(Bill bill) {
        if (bill == null) {
            return 0.0;
        }
        return bill.getBalance() * (coveragePercent / 100.0);
    }

    @Override
    public Payment pay(Bill bill, double amount, String receivedBy) throws PaymentException {
        if (bill == null) {
            throw new PaymentException("", amount, "Bill is required for payment.");
        }
        if (bill.getStatus().isFinal()) {
            throw new PaymentException(bill.getId(), amount,
                    "Cannot pay a " + bill.getStatus().getLabel().toLowerCase() + " bill.");
        }
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new PaymentException(bill.getId(), amount, "Payment amount must be greater than zero.");
        }

        // insurance only pays up to the covered fraction of the remaining balance
        double covered = getCoveredAmount(bill);
        double payable = Math.min(amount, covered);
        if (payable <= 0.0001) {
            throw new PaymentException(bill.getId(), amount, "Insurance coverage amount is zero for this bill.");
        }

        try {
            return new Payment("PENDING", bill.getId(), payable, getMethodName(), LocalDateTime.now(), receivedBy);
        } catch (ValidationException e) {
            throw new PaymentException(bill.getId(), payable, e.getMessage());
        }
    }

    @Override
    public String getMethodName() {
        return "Insurance";
    }
}