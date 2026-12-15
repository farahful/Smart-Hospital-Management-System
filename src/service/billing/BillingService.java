package service.billing;

import exception.DuplicateRecordException;
import exception.HospitalException;
import exception.InvalidOperationException;
import exception.PaymentException;
import exception.RecordNotFoundException;
import exception.StorageException;
import io.Repository;
import model.billing.Bill;
import model.billing.BillItem;
import model.billing.Payment;
import model.clinic.Consultation;
import model.pharmacy.Prescription;
import model.pharmacy.PrescriptionItem;
import model.staff.Doctor;
import model.staff.Role;
import model.staff.Worker;
import pattern.payment.IPaymentStrategy;
import service.clinic.ConsultationService;
import service.people.AuthService;
import service.people.DoctorService;
import util.IdGenerator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// coordinates billing, discounts, payments (via IPaymentStrategy), and revenue queries
public class BillingService {
    private final Repository<Bill> billRepo;
    private final Repository<Payment> paymentRepo;
    private final ConsultationService consultationService;
    private final DoctorService doctorService;
    private final IdGenerator idGenerator;
    private AuthService authService;

    public BillingService(Repository<Bill> br, Repository<Payment> pr,
                          ConsultationService cs, DoctorService ds, IdGenerator gen) {
        this.billRepo = br;
        this.paymentRepo = pr;
        this.consultationService = cs;
        this.doctorService = ds;
        this.idGenerator = gen;
    }

    // optional setter so applyDiscount can enforce Accountant/Admin permission without changing the UML constructor
    public void setAuthService(AuthService authService) {
        this.authService = authService;
    }

    public Bill createBill(String consultationId) throws HospitalException {
        if (findByConsultation(consultationId) != null) {
            throw new DuplicateRecordException("Bill for consultation", consultationId);
        }
        Consultation consultation = consultationService.findById(consultationId);
        if (consultation == null) {
            throw new RecordNotFoundException("Consultation", consultationId);
        }
        Doctor doctor = doctorService.findDoctor(consultation.getDoctorId());
        if (doctor == null) {
            throw new RecordNotFoundException("Doctor", consultation.getDoctorId());
        }

        Bill bill = new Bill(
                idGenerator.nextId("BILL"),
                consultation.getPatientId(),
                consultationId,
                LocalDate.now()
        );
        bill.addItem(new BillItem(
                "Consultation - Dr. " + doctor.getFullName(),
                "Consultation",
                1,
                doctor.getConsultationFee()
        ));
        billRepo.add(bill);
        return bill;
    }

    // called by PharmacyService after dispensing medicines, adds one BillItem per dispensed item
    public void addPrescriptionItems(String consultationId, Prescription p) throws HospitalException {
        if (p == null) {
            return;
        }
        Bill bill = findByConsultation(consultationId);
        if (bill == null) {
            bill = createBill(consultationId);
        }
        for (PrescriptionItem item : p.getItems()) {
            if (item.isDispensed()) {
                bill.addItem(new BillItem(
                        item.getMedicineName(),
                        "Medicine",
                        item.getQuantity(),
                        item.getUnitPrice()
                ));
            }
        }
        billRepo.update(bill);
    }

    public void applyDiscount(String billId, double amount) throws HospitalException {
        if (authService != null) {
            Worker current = authService.getCurrentWorker();
            if (current == null || (current.getRole() != Role.ACCOUNTANT && current.getRole() != Role.ADMIN)) {
                throw new InvalidOperationException("applyDiscount",
                        "Only an Accountant or Administrator can apply a discount.");
            }
        }
        Bill bill = requireBill(billId);
        bill.applyDiscount(amount);
        billRepo.update(bill);
    }

    public Payment pay(String billId, IPaymentStrategy strategy, double amount, String workerId)
            throws HospitalException {
        if (strategy == null) {
            throw new PaymentException(billId, amount, "Please select a payment method.");
        }
        Bill bill = requireBill(billId);
        if (bill.getStatus().isFinal()) {
            throw new InvalidOperationException("pay",
                    "Cannot pay a " + bill.getStatus().getLabel().toLowerCase() + " bill.");
        }
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0 || amount > bill.getBalance() + 0.0001) {
            throw new PaymentException(billId, amount,
                    String.format("Amount must be greater than 0 and at most %.2f EGP.", bill.getBalance()));
        }

        // run strategy first so a declined card never modifies the bill or saves a payment
        Payment processed = strategy.pay(bill, amount, workerId);
        Payment payment = new Payment(
                idGenerator.nextId("PAY"),
                bill.getId(),
                processed.getAmount(),
                strategy.getMethodName(),
                LocalDateTime.now(),
                workerId
        );

        // save payment first, if updating the bill fails, undo the saved payment
        paymentRepo.add(payment);
        try {
            bill.addPayment(payment.getAmount());
            billRepo.update(bill);
        } catch (HospitalException e) {
            try {
                paymentRepo.delete(payment.getId());
            } catch (HospitalException undoError) {
                e.addSuppressed(undoError);
            }
            throw e;
        }
        return payment;
    }

    public void cancelBill(String billId) throws HospitalException {
        Bill bill = requireBill(billId);
        bill.cancel();
        billRepo.update(bill);
    }

    public Bill findById(String id) {
        return billRepo.findById(id);
    }

    public Bill findByConsultation(String consultationId) {
        if (consultationId == null) {
            return null;
        }
        for (Bill bill : billRepo.findAll()) {
            if (consultationId.equals(bill.getConsultationId())) {
                return bill;
            }
        }
        return null;
    }

    public List<Bill> getAllBills() {
        return billRepo.findAll();
    }

    public List<Bill> getUnpaid() {
        List<Bill> result = new ArrayList<>();
        for (Bill bill : billRepo.findAll()) {
            if (!bill.getStatus().isFinal()) {
                result.add(bill);
            }
        }
        return result;
    }

    public List<Bill> getByPatient(String patientId) {
        List<Bill> result = new ArrayList<>();
        if (patientId == null) {
            return result;
        }
        for (Bill bill: billRepo.findAll()) {
            if (patientId.equals(bill.getPatientId())) {
                result.add(bill);
            }
        }
        return result;
    }

    public List<Payment> getPaymentsByBill(String billId) {
        List<Payment> result = new ArrayList<>();
        if (billId == null) {
            return result;
        }
        for (Payment p: paymentRepo.findAll()) {
            if (billId.equals(p.getBillId())) {
                result.add(p);
            }
        }
        return result;
    }

    // used by RevenueReport to calculate total billed and unpaid balance in a date range
    public List<Bill> getBills(LocalDate from, LocalDate to) {
        List<Bill> result = new ArrayList<>();
        for (Bill bill : billRepo.findAll()) {
            LocalDate d = bill.getDate();
            if (!d.isBefore(from) && !d.isAfter(to)) {
                result.add(bill);
            }
        }
        return result;
    }

    // used by RevenueReport and getRevenue to filter payments in a date range
    public List<Payment> getPayments(LocalDate from, LocalDate to) {
        List<Payment> result = new ArrayList<>();
        for (Payment p : paymentRepo.findAll()) {
            LocalDate d = p.getDateTime().toLocalDate();
            if (!d.isBefore(from) && !d.isAfter(to)) {
                result.add(p);
            }
        }
        return result;
    }

    public double getRevenue(LocalDate from, LocalDate to) {
        double total = 0.0;
        for (Payment p : getPayments(from, to)) {
            total += p.getAmount();
        }
        return total;
    }

    private Bill requireBill(String billId) throws RecordNotFoundException {
        Bill bill = billRepo.findById(billId);
        if (bill == null) {
            throw new RecordNotFoundException("Bill", billId);
        }
        return bill;
    }
}