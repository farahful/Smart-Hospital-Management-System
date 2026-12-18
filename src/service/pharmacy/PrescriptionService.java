package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import exception.HospitalException;
import exception.InvalidOperationException;
import exception.OutOfStockException;
import exception.RecordNotFoundException;
import exception.ValidationException;
import io.Repository;
import model.Medicine;
import model.Patient;
import model.Prescription;
import model.PrescriptionItem;
import model.PrescriptionStatus;
import util.IdGenerator;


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

    public void cancel(String id) throws HospitalException {
        updateStatus(id, PrescriptionStatus.CANCELLED);    
    }

    // Changes a copy, so the stored prescription stays as it was if saving fails
    public void updateStatus(String id, PrescriptionStatus s) throws HospitalException {
        Prescription current = findById(id);
        if (current == null) {
            throw new RecordNotFoundException("Prescription", id);
        }
        Prescription copy = Prescription.fromCsv(current.toCsv());
        copy.changeStatus(s);
        prescriptionRepo.update(copy);
    }
    
    // Saves which items were given and the new status, on a copy (used by PharmacyService)
    public void markDispensed(String id, List<String> medicineIds, PrescriptionStatus next)
            throws HospitalException {
        Prescription current = findById(id);
        if (current == null) {
            throw new RecordNotFoundException("Prescription", id);
        }
        Prescription copy = Prescription.fromCsv(current.toCsv());
        for (PrescriptionItem item : copy.getItems()) {
            if (medicineIds.contains(item.getMedicineId())) {
                item.setDispensed(true);
            }
        }
        if (copy.getStatus() != next) {    // a second partial dispense keeps its status
            copy.changeStatus(next);
        }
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
            if (p.getStatus() == PrescriptionStatus.PENDING
                    || p.getStatus() == PrescriptionStatus.PARTIALLY_DISPENSED) {
                result.add(p);
            }
        }
        return result;
    }

    // Helpers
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