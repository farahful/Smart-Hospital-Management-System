package model.pharmacy;

import exception.HospitalException;
import exception.InvalidOperationException;
import exception.ValidationException;
import model.clinic.Consultation;
import model.Identifiable;
import model.people.Patient;
import model.staff.Doctor;
import pattern.state.PrescriptionState;
import util.Validator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// el rosheta kolaha
// Context of the State pattern: it holds its current PrescriptionState and passes
// cancel / dispense requests to it. The state decides what is allowed and what comes next.
public class Prescription implements Identifiable {

    // Variables
    private static final String ITEM_SEPARATOR = ";";
    private final String id;
    private final String consultationId;
    private final String patientId;
    private final String doctorId;
    private final LocalDate date;
    private final List<PrescriptionItem> items = new ArrayList<>();
    private PrescriptionState state = PrescriptionState.PENDING;
    private final String notes;

    // Constructor
    public Prescription(String id, String consultationId, String patientId, String doctorId,
                        LocalDate date, String notes) throws ValidationException {
        Validator.requireNotEmpty(id, "Prescription id");
        Validator.requireNotEmpty(consultationId, "Consultation id");
        Validator.requireNotEmpty(patientId, "Patient id");
        Validator.requireNotEmpty(doctorId, "Doctor id");
        if (date == null) {
            throw new ValidationException("Prescription date is required");
        }
        this.id = id.trim();
        this.consultationId = consultationId.trim();
        this.patientId = patientId.trim();
        this.doctorId = doctorId.trim();
        this.date = date;
        this.notes = checkNotes(notes);
    }

    // Getters
    @Override
    public String getId() { return id; }
    public String getConsultationId() { return consultationId; }
    public String getPatientId() { return patientId; }
    public String getDoctorId() { return doctorId; }
    public LocalDate getDate() { return date; }
    public PrescriptionState getStatus() { return state; }
    public String getNotes() { return notes; }
    public List<PrescriptionItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    // Items (only while the state allows it)
    public void addItem(PrescriptionItem item) throws ValidationException, InvalidOperationException {
        requireEditable("add an item");
        if (item == null) {
            throw new ValidationException("Prescription item is required");
        }
        for (PrescriptionItem existing : items) {
            if (existing.getMedicineId().equals(item.getMedicineId())) {
                throw new ValidationException(item.getMedicineName() + " is already in this prescription");
            }
        }
        items.add(item);
    }

    public void removeItem(int index) throws ValidationException, InvalidOperationException {
        requireEditable("remove an item");
        if (index < 0 || index >= items.size()) {
            throw new ValidationException("The selected item does not exist");
        }
        items.remove(index);
    }

    public double getTotalCost() {
        double total = 0;
        for (PrescriptionItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    // Requests handled by the current state
    public void cancel() throws InvalidOperationException {
        state.cancel(this);
    }

    /**
     * Marks the given medicines as given to the patient and moves the prescription on:
     * every item given -> DISPENSED, otherwise PARTIALLY_DISPENSED.
     * The state is asked first, so a refused request changes nothing.
     */
    public void markItemsDispensed(List<String> medicineIds)
            throws ValidationException, InvalidOperationException {
        if (medicineIds == null || medicineIds.isEmpty()) {
            throw new ValidationException("Select at least one item to dispense");
        }
        for (String medicineId : medicineIds) {
            boolean found = false;
            for (PrescriptionItem item : items) {
                found = found || item.getMedicineId().equals(medicineId);
            }
            if (!found) {
                throw new ValidationException("Medicine " + medicineId + " is not in this prescription");
            }
        }
        boolean allGiven = true;
        for (PrescriptionItem item : items) {
            if (!item.isDispensed() && !medicineIds.contains(item.getMedicineId())) {
                allGiven = false;
            }
        }
        if (allGiven) {
            state.dispenseAll(this);
        } else {
            state.dispensePartially(this);
        }
        for (PrescriptionItem item : items) {
            if (medicineIds.contains(item.getMedicineId())) {
                item.setDispensed(true);
            }
        }
    }

    // Called by the state objects (same package) to move the prescription on
    public void setState(PrescriptionState next) {
        this.state = next;
    }

    // File
    @Override
    public String toCsv() {
        List<String> itemTexts = new ArrayList<>();
        for (PrescriptionItem item : items) {
            itemTexts.add(item.toCsv());
        }
        return String.join(",",
                id, consultationId, patientId, doctorId,
                date.toString(), state.getName(), notes,
                String.join(ITEM_SEPARATOR, itemTexts));
    }

    public static Prescription fromCsv(String line) {
        try {
            String[] f = line.split(",", -1);
            if (f.length != 8) {
                throw new ValidationException("Expected 8 fields but found " + f.length);
            }
            Prescription p = new Prescription(f[0], f[1], f[2], f[3],
                    Validator.parseDate(f[4], "Date"), f[6]);
            PrescriptionState stored = PrescriptionState.fromName(f[5]);
            if (f[7].trim().isEmpty()) {
                throw new ValidationException("A prescription needs at least one item");
            }
            for (String text : f[7].split(ITEM_SEPARATOR)) {
                p.addItem(PrescriptionItem.fromCsv(text));   // still PENDING here, so adding is allowed
            }
            p.state = stored;    // restore what was saved; loading is not a status change
            return p;
        } catch (HospitalException e) {
            throw new IllegalArgumentException("Bad prescription: " + e.getMessage(), e);
        }
    }

    // Helpers
    private void requireEditable(String action) throws InvalidOperationException {
        if (!state.canEditItems()) {
            throw new InvalidOperationException(action,
                    "Cannot " + action + " when the prescription is " + state.getLabel());
        }
    }

    private static String checkNotes(String notes) throws ValidationException {
        String text = (notes == null) ? "" : notes.trim();
        if (text.contains(",")) {
            throw new ValidationException("Notes must not contain commas");
        }
        if (text.contains("\n") || text.contains("\r")) {
            throw new ValidationException("Notes must be on one line");
        }
        return text;
    }
}
