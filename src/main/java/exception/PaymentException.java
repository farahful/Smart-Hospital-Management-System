package exception;

// thrown when a payment cannot be processed or declined
public class PaymentException extends HospitalException {
    private final String billId;
    private final double amount;

    public PaymentException(String message) {
        this("", 0.0, message);
    }
    public PaymentException(String billId, String message) {
        this(billId, 0.0, message);
    }
    public PaymentException(String billId, double amount, String message) {
        super(message);
        this.billId = billId;
        this.amount = amount;
    }

    public String getBillId() {
        return billId;
    }
    public double getAmount() {
        return amount;
    }
}
