package service.pharmacy;

import exception.HospitalException;
import exception.InvalidOperationException;
import exception.OutOfStockException;
import exception.RecordNotFoundException;
import exception.ValidationException;
import io.Repository;
import model.people.Patient;
import model.pharmacy.Medicine;
import model.pharmacy.Prescription;
import model.pharmacy.PrescriptionItem;
import service.people.PatientService;
import util.IdGenerator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// checks the prescription rules (such as allergies, expiry and one per consultation) and manages creating, updating, cancelling and finding prescriptions.
public class PrescriptionService {

    // Variables
    private static final String ID_PREFIX = "RX";
    private final Repository<Prescription> prescriptionRepo;
    private final InventoryService inventoryService;
    private final PatientService patientService;
    private final IdGenerator idGenerator;

    // Constructor
    public PrescriptionService(Repository<Prescription> repo, InventoryService inv,
                               PatientService ps, IdGenerator gen) {
        this.prescriptionRepo = repo;
        this.inventoryService = inv;
        this.patientService = ps;
        this.idGenerator = gen;
    }

    public Prescription createPrescription(String consultationId, String patientId, String doctorId,
                                           List<PrescriptionItem> items, String notes)
            throws HospitalException {
        if (items == null || items.isEmpty()) {
            throw new ValidationException("A prescription needs at least one item");
        }
        if (consultationId != null && findByConsultation(consultationId.trim()) != null) {
            throw new InvalidOperationException("create prescription",
                    "This consultation already has a prescription");
        }
        Patient patient = patientService.findById(patientId);
        if (patient == null) {
            throw new RecordNotFoundException("Patient", patientId);
        }
        for (PrescriptionItem item : items) {
            checkItem(patient, item);
        }

        Prescription p = new Prescription(idGenerator.nextId(ID_PREFIX), consultationId,
                patientId, doctorId, LocalDate.now(), notes);
        for (PrescriptionItem item : items) {
            p.addItem(item);    // rejects the same medicine twice
        }
        prescriptionRepo.add(p);
        return p;
    }

    public void checkAllergy(Patient p, Medicine m) throws InvalidOperationException {
        boolean allergic = p.hasAllergy(m.getName()) || p.hasAllergy(m.getGenericName());
        for (String contraindication : m.getContraindications()) {
            allergic = allergic || p.hasAllergy(contraindication);
        }
        if (allergic) {
            throw new InvalidOperationException("prescribe",
                    m.getName() + " is not safe for this patient because of an allergy");
        }
    }

    // The prescription's own state decides if cancelling is allowed
    public void cancel(String id) throws HospitalException {
        Prescription copy = copyOf(id);
        copy.cancel();
        prescriptionRepo.update(copy);
    }

    // Saves which items were given; the state moves on by itself (used by PharmacyService)
    public void markDispensed(String id, List<String> medicineIds) throws HospitalException {
        Prescription copy = copyOf(id);
        copy.markItemsDispensed(medicineIds);
        prescriptionRepo.update(copy);
    }

    // Puts an earlier version back when a later step fails
    public void restore(Prescription original) throws HospitalException {
        prescriptionRepo.update(original);
    }

    public Prescription findById(String id) {
        return prescriptionRepo.findById(id);
    }

    public Prescription findByConsultation(String consultationId) {
        for (Prescription p : prescriptionRepo.findAll()) {
            if (p.getConsultationId().equals(consultationId)) {
                return p;
            }
        }
        return null;
    }

    public List<Prescription> getByPatient(String patientId) {
        List<Prescription> result = new ArrayList<>();
        for (Prescription p : prescriptionRepo.findAll()) {
            if (p.getPatientId().equals(patientId)) {
                result.add(p);
            }
        }
        return result;
    }

    public List<Prescription> getPending() {
        List<Prescription> result = new ArrayList<>();
        for (Prescription p : prescriptionRepo.findAll()) {
            if (p.getStatus().isOpen()) {      // PENDING or PARTIALLY_DISPENSED
                result.add(p);
            }
        }
        return result;
    }

    // Helpers
    // Changes are made on a copy, so the stored prescription stays as it was if saving fails
    private Prescription copyOf(String id) throws HospitalException {
        Prescription current = findById(id);
        if (current == null) {
            throw new RecordNotFoundException("Prescription", id);
        }
        return Prescription.fromCsv(current.toCsv());
    }

    private void checkItem(Patient patient, PrescriptionItem item) throws HospitalException {
        if (item == null) {
            throw new ValidationException("Prescription item is required");
        }
        Medicine m = inventoryService.findById(item.getMedicineId());
        if (m == null) {
            throw new RecordNotFoundException("Medicine", item.getMedicineId());
        }
        if (m.isExpired()) {
            throw new OutOfStockException(m.getId(), item.getQuantity(), 0);
        }
        checkAllergy(patient, m);
    }
}
