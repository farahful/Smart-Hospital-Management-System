import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

import exception.HospitalException;
import exception.InvalidOperationException;
import exception.ValidationException;
import util.Validator;

// el rosheta kolaha 
public class Prescription implements Identifiable{
    
    // Variables
    private static final String ITEM_SEPARATOR = ";";
    private final String id;                 
    private final String consultationId;
    private final String patientId;
    private final String doctorId;
    private final LocalDate date;
    private final List<PrescriptionItem> items = new ArrayList<>();
    private PrescriptionStatus status = PrescriptionStatus.PENDING;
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
    public PrescriptionStatus getStatus() { return status; }
    public String getNotes() { return notes; }
    public List<PrescriptionItem> getItems() {
        return Collections.unmodifiableList(items);
    }
    
    public void addItem(PrescriptionItem item) throws ValidationException, InvalidOperationException {
        requirePending("add an item");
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
        requirePending("remove an item");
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
    
    public void changeStatus(PrescriptionStatus next) throws InvalidOperationException {
        if (!status.canTransitionTo(next)) {
            throw new InvalidOperationException("change status",
                    "Cannot change a prescription from " + describe(status) + " to " + describe(next));
        }
        status = next;
    }
    
    @Override
    public String toCsv() {
        List<String> itemTexts = new ArrayList<>();
        for (PrescriptionItem item : items) {
            itemTexts.add(item.toCsv());
        }
        return String.join(",",
                id, consultationId, patientId, doctorId,
                date.toString(), status.name(), notes,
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
            PrescriptionStatus stored = parseStatus(f[5]);
            if (f[7].trim().isEmpty()) {
                throw new ValidationException("A prescription needs at least one item");
            }
            for (String text : f[7].split(ITEM_SEPARATOR)) {
                p.addItem(PrescriptionItem.fromCsv(text));  
            }
            p.status = stored;    
            return p;
        } catch (HospitalException e) {
            throw new IllegalArgumentException("Bad prescription: " + e.getMessage(), e);
        }
    }
    
    private void requirePending(String action) throws InvalidOperationException {
        if (status != PrescriptionStatus.PENDING) {
            throw new InvalidOperationException(action,
                    "Cannot " + action + " when the prescription is " + describe(status));
        }
    }

   
    private static String describe(PrescriptionStatus s) {
        return String.valueOf(s).toLowerCase().replace('_', ' ');
    }

    private static PrescriptionStatus parseStatus(String text) throws ValidationException {
        try {
            return PrescriptionStatus.valueOf(text.trim());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Unknown prescription status: " + text);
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
