package pattern.payment;

import exception.PaymentException;
import exception.ValidationException;
import model.billing.Bill;
import model.billing.Payment;
import util.Validator;

import java.time.LocalDateTime;

// strategy implementation for direct cash payments
public class CashPayment implements IPaymentStrategy {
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
            // temporary ID is replaced with the generated PAY-xxx ID in BillingService
            return new Payment("PENDING", bill.getId(), amount, getMethodName(), LocalDateTime.now(), receivedBy);
        } catch (ValidationException e) {
            throw new PaymentException(bill.getId(), amount, e.getMessage());
        }
    }

    @Override
    public String getMethodName() {
        return "Cash";
    }
}
