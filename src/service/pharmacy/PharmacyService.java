package service.pharmacy;

import exception.HospitalException;
import exception.InvalidOperationException;
import exception.OutOfStockException;
import exception.RecordNotFoundException;
import model.pharmacy.Medicine;
import model.pharmacy.Prescription;
import model.pharmacy.PrescriptionItem;
import model.staff.Pharmacist;
import service.billing.BillingService;
import util.Validator;

import java.util.ArrayList;
import java.util.List;

// PharmacyService handles:
//InventoryService removes the medicines from stock.
//PrescriptionService saves what was given and the new status.
//BillingService adds the medicines to the bill.

public class PharmacyService {

    // Variables
    private final PrescriptionService prescriptionService;
    private final InventoryService inventoryService;
    private BillingService billingService;    // set later

    // Constructor
    public PharmacyService(PrescriptionService ps, InventoryService inv) {
        this.prescriptionService = ps;
        this.inventoryService = inv;
    }

    // Finish the whole phharmacy services as give out medicine and check stock and so on then care about money
    public void setBillingService(BillingService bs) {
        this.billingService = bs;
    }

    // One line for each problem
    public List<String> validateStockAndExpiry(Prescription p) {
        List<String> problems = new ArrayList<>();
        for (PrescriptionItem item : p.getItems()) {
            if (item.isDispensed()) {
                continue;
            }
            Medicine m = inventoryService.findById(item.getMedicineId());
            if (m == null) {
                problems.add(item.getMedicineName() + ": not found in the inventory");
            } else if (m.isExpired()) {
                problems.add(m.getName() + ": expired");
            } else if (m.getQuantity() < item.getQuantity()) {
                problems.add(m.getName() + ": only " + m.getQuantity() + " left, "
                        + item.getQuantity() + " requested");
            }
        }
        return problems;
    }

    // All or nothing
    public void dispense(String prescriptionId, String pharmacistId) throws HospitalException {
        Prescription p = requireOpen(prescriptionId, pharmacistId);
        List<PrescriptionItem> toGive = new ArrayList<>();
        for (PrescriptionItem item : p.getItems()) {
            if (item.isDispensed()) {
                continue;
            }
            checkStock(item);    // check everything before changing anything
            toGive.add(item);
        }
        give(p, toGive);
    }

    // Gives only the items that are available now
    public void dispensePartial(String prescriptionId, String pharmacistId) throws HospitalException {
        Prescription p = requireOpen(prescriptionId, pharmacistId);
        List<PrescriptionItem> toGive = new ArrayList<>();
        for (PrescriptionItem item : p.getItems()) {
            if (item.isDispensed()) {
                continue;
            }
            if (inventoryService.checkAvailability(item.getMedicineId(), item.getQuantity())) {
                toGive.add(item);
            }
        }
        if (toGive.isEmpty()) {
            throw new InvalidOperationException("dispense", "None of the items are available");
        }
        give(p, toGive);    // the prescription itself becomes DISPENSED or PARTIALLY_DISPENSED
    }

    public List<Prescription> getPendingPrescriptions() {
        return prescriptionService.getPending();
    }

    // Helpers
    private Prescription requireOpen(String id, String pharmacistId) throws HospitalException {
        Validator.requireNotEmpty(pharmacistId, "Pharmacist id");
        if (billingService == null) {
            throw new InvalidOperationException("dispense", "Billing is not available");
        }
        Prescription p = prescriptionService.findById(id);
        if (p == null) {
            throw new RecordNotFoundException("Prescription", id);
        }
        if (!p.getStatus().isOpen()) {    // already dispensed or cancelled
            throw new InvalidOperationException("dispense",
                    "This prescription is already " + p.getStatus().getLabel());
        }
        return p;
    }

    private void checkStock(PrescriptionItem item) throws HospitalException {
        Medicine m = inventoryService.findById(item.getMedicineId());
        if (m == null) {
            throw new RecordNotFoundException("Medicine", item.getMedicineId());
        }
        int available = m.isExpired() ? 0 : m.getQuantity();
        if (available < item.getQuantity()) {
            throw new OutOfStockException(m.getId(), item.getQuantity(), available);
        }
    }

    // Stock, then status, then bill. If a step fails, the earlier ones are undone.
    private void give(Prescription original, List<PrescriptionItem> toGive)
            throws HospitalException {
        Prescription newlyGiven = billingCopy(original, toGive);
        List<PrescriptionItem> reduced = new ArrayList<>();
        List<String> ids = new ArrayList<>();
        boolean statusSaved = false;
        try {
            for (PrescriptionItem item : toGive) {
                inventoryService.reduceStock(item.getMedicineId(), item.getQuantity());
                reduced.add(item);
                ids.add(item.getMedicineId());
            }
            prescriptionService.markDispensed(original.getId(), ids);
            statusSaved = true;
            billingService.addPrescriptionItems(original.getConsultationId(), newlyGiven);
        } catch (HospitalException | RuntimeException e) {
            undo(original, statusSaved, reduced, e);
            throw e;
        }
    }

    // Holds only the items given now, so an earlier partial dispense is not billed twice
    private Prescription billingCopy(Prescription p, List<PrescriptionItem> toGive)
            throws HospitalException {
        Prescription copy = new Prescription(p.getId(), p.getConsultationId(), p.getPatientId(),
                p.getDoctorId(), p.getDate(), p.getNotes());
        for (PrescriptionItem item : toGive) {
            PrescriptionItem given = PrescriptionItem.fromCsv(item.toCsv());
            given.setDispensed(true);
            copy.addItem(given);
        }
        return copy;
    }

    private void undo(Prescription original, boolean statusSaved,
                      List<PrescriptionItem> reduced, Exception cause) {
        if (statusSaved) {
            try {
                prescriptionService.restore(original);
            } catch (HospitalException e) {
                cause.addSuppressed(e);
            }
        }
        for (PrescriptionItem item : reduced) {
            try {
                inventoryService.restock(item.getMedicineId(), item.getQuantity());
            } catch (HospitalException e) {
                cause.addSuppressed(e);
            }
        }
    }
}
