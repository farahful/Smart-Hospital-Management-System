package pattern.payment;

import exception.PaymentException;
import model.billing.Bill;
import model.billing.Payment;

// strategy pattern: interchangeable payment methods processed uniformly by BillingService
public interface IPaymentStrategy {
    Payment pay(Bill bill, double amount, String receivedBy) throws PaymentException;
    String getMethodName();
}
