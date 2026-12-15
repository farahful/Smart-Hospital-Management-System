package pattern.payment;

import exception.PaymentException;
import exception.ValidationException;
import model.billing.Bill;
import model.billing.Payment;
import util.Validator;
import java.time.LocalDateTime;

// strategy implementation for card payments (stores masked last 4 digits; declines cards ending in 0000)
public class CardPayment implements IPaymentStrategy {
    private final String cardNumber;

    public CardPayment(String cardNumber) throws ValidationException {
        if (cardNumber == null) {
            throw new ValidationException("Card number", "Card number is required.");
        }
        String digits = cardNumber.replaceAll("[\\s-]", "");
        if (!digits.matches("\\d{16}")) {
            throw new ValidationException("Card number", "Card number must be exactly 16 digits.");
        }
        // keep only the last 4 digits so raw card numbers are never stored in memory
        this.cardNumber = "**** " + digits.substring(12);
    }

    public String getCardNumber() {
        return cardNumber;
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
        try {
            Validator.validateAmount(amount, bill.getBalance());
        } catch (ValidationException e) {
            throw new PaymentException(bill.getId(), amount, e.getMessage());
        }

        // simulate card terminal decline for testing failure handling without touching the bill
        if (cardNumber.endsWith("0000")) {
            throw new PaymentException(bill.getId(), amount,
                    "Card declined by payment terminal (" + cardNumber + ").");
        }

        try {
            return new Payment("PENDING", bill.getId(), amount, getMethodName(), LocalDateTime.now(), receivedBy);
        } catch (ValidationException e) {
            throw new PaymentException(bill.getId(), amount, e.getMessage());
        }
    }

    @Override
    public String getMethodName() {
        return "Card";
    }
}