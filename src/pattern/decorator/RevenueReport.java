package pattern.decorator;

import exception.ValidationException;
import model.billing.Bill;
import model.billing.Payment;
import model.billing.PaymentStatus;
import service.billing.BillingService;
import util.Validator;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.time.LocalDate;

public class RevenueReport implements IReport {

    private final BillingService billingService;

    public RevenueReport(BillingService bs) {
        this.billingService = bs;
    }

    @Override
    public String getTitle() {
        return "Revenue";
    }

    @Override
    public String generate(LocalDate from, LocalDate to) throws ValidationException {
        Validator.validateDateRange(from, to);
        List<Bill> bills = billingService.getBills(from, to);
        List<Payment> payments = billingService.getPayments(from, to);
        if (bills.isEmpty() && payments.isEmpty()) {
            return "No data for this period";
        }
        double billed = 0;
        double unpaid = 0;
        for (Bill b : bills) {
            if (b.getStatus() != PaymentStatus.CANCELLED) {
                billed += b.getTotal();
                unpaid += b.getBalance();
            }
        }
        double paid = 0;
        // An empty list with two columns: method and money.
        Map<String, Double> byMethod = new TreeMap<>();
        for (Payment p : payments) {
            paid += p.getAmount();
            byMethod.merge(p.getMethodName(), p.getAmount(), Double::sum);
        }
        StringBuilder text = new StringBuilder(String.format(
                "Total billed: %.2f EGP%nTotal paid: %.2f EGP%nUnpaid balance: %.2f EGP%n",
                billed, paid, unpaid));
        byMethod.forEach((method, sum) ->
                text.append(String.format("%s: %.2f EGP%n", method, sum)));
        return text.toString();
    }
}
