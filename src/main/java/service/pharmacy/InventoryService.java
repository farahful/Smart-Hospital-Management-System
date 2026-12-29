package service.pharmacy;

import exception.DuplicateRecordException;
import exception.HospitalException;
import exception.OutOfStockException;
import exception.RecordNotFoundException;
import exception.ValidationException;
import io.Repository;
import model.pharmacy.Medicine;
import util.IdGenerator;
import util.Validator;

import java.util.ArrayList;
import java.util.List;

// pharmacy's stock of medicines
public class InventoryService {

    // Variables
    private static final String ID_PREFIX = "MED";
    private final Repository<Medicine> medicineRepo;
    private final IdGenerator idGenerator;

    // Constructor
    public InventoryService(Repository<Medicine> repo, IdGenerator gen) {
        this.medicineRepo = repo;
        this.idGenerator = gen;
    }

    // Adds a new medicine. The id of m is only a placeholder (e.g. "NEW"):
    // the saved copy gets the next MED id and is returned.
    public Medicine addMedicine(Medicine m) throws HospitalException {
        validate(m);
        rejectDuplicateName(m.getName(), null);

        Medicine saved = new Medicine(
                idGenerator.nextId(ID_PREFIX), m.getName(), m.getGenericName(), m.getCategory(),
                m.getPrice(), m.getQuantity(), m.getReorderLevel(), m.getExpiryDate());
        saved.setContraindications(m.getContraindications());
        medicineRepo.add(saved);
        return saved;
    }

    public void updateMedicine(Medicine m) throws HospitalException {
        validate(m);
        require(m.getId());
        rejectDuplicateName(m.getName(), m.getId());
        medicineRepo.update(m);
    }

    public void restock(String id, int qty) throws HospitalException {
        Medicine m = require(id);
        int oldQuantity = m.getQuantity();
        m.addStock(qty);  
        saveQuantity(m, oldQuantity);
    }

    public void reduceStock(String id, int qty) throws HospitalException {
        Medicine m = require(id);
        if (m.isExpired()) {
            throw new OutOfStockException(id, qty, 0);    
        }
        int oldQuantity = m.getQuantity();
        m.reduceStock(qty);
        saveQuantity(m, oldQuantity);
    }

    public boolean checkAvailability(String id, int qty) {
        Medicine m = findById(id);
        return m != null && qty > 0 && !m.isExpired() && m.getQuantity() >= qty;
    }

    public Medicine findById(String id) {
        return medicineRepo.findById(id);
    }

    public List<Medicine> search(String keyword) {
        String text = (keyword == null) ? "" : keyword.trim().toLowerCase();
        List<Medicine> result = new ArrayList<>();
        for (Medicine m : medicineRepo.findAll()) {
            if (m.getName().toLowerCase().contains(text)
                    || m.getGenericName().toLowerCase().contains(text)) {
                result.add(m);
            }
        }
        return result;
    }

    public List<Medicine> getLowStock() {
        List<Medicine> result = new ArrayList<>();
        for (Medicine m : medicineRepo.findAll()) {
            if (m.isLowStock()) {
                result.add(m);
            }
        }
        return result;
    }

    public List<Medicine> getExpired() {
        List<Medicine> result = new ArrayList<>();
        for (Medicine m : medicineRepo.findAll()) {
            if (m.isExpired()) {
                result.add(m);
            }
        }
        return result;
    }

    public List<Medicine> getAll() {
        return new ArrayList<>(medicineRepo.findAll());
    }

    
    private Medicine require(String id) throws RecordNotFoundException {
        Medicine m = findById(id);
        if (m == null) {
            throw new RecordNotFoundException("Medicine", id);
        }
        return m;
    }

    private void validate(Medicine m) throws ValidationException {
        if (m == null) {
            throw new ValidationException("Medicine is required");
        }
        Validator.validateMedicine(m.getName(), m.getPrice(), m.getQuantity(),
                m.getReorderLevel(), m.getExpiryDate());
    }

  
    private void rejectDuplicateName(String name, String ownId) throws DuplicateRecordException {
        for (Medicine other : medicineRepo.findAll()) {
            if (other.getName().equalsIgnoreCase(name) && !other.getId().equals(ownId)) {
                throw new DuplicateRecordException("Medicine", name);
            }
        }
    }

    // we save in file if save failed we keep the object memory old quantity 
    private void saveQuantity(Medicine m, int oldQuantity) throws HospitalException {
        try {
            medicineRepo.update(m);
        } catch (HospitalException e) {
            m.setQuantity(oldQuantity);
            throw e;
        }
    }
}
