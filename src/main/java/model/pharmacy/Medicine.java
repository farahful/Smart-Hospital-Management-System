package model.pharmacy;

import exception.OutOfStockException;
import exception.ValidationException;
import model.Identifiable;
import util.Validator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

 // medicines.csv line:
 // id,name,genericName,category,price,quantity,reorderLevel,expiryDate,contraindications
 // MED-001,Panadol,Paracetamol,Painkiller,25.5,100,10,2027-06-30,Aspirin;Ibuprofen

// Class for one kind of medicine holds all its data 
public class Medicine implements Identifiable  {
    
    // Variables
    public static final int DEFAULT_REORDER_LEVEL = 10;
    private static final String LIST_SEPARATOR = ";";
    private final String id;                       
    private String name;                           
    private String genericName;                    
    private String category;                        
    private double price;                         
    private int quantity;                           
    private int reorderLevel;                      
    private LocalDate expiryDate;
    private final List<String> contraindications = new ArrayList<>();
    
    // Constructor
    public Medicine(String id, String name, String genericName, String category,
                    double price, int quantity, int reorderLevel, LocalDate expiryDate)
            throws ValidationException {
        Validator.requireNotEmpty(id, "Medicine id");
        Validator.validateMedicine(name, price, quantity, reorderLevel, expiryDate);
        Validator.requireNotEmpty(genericName, "Generic name");
        Validator.requireNotEmpty(category, "Category");
        this.id = id.trim();
        this.name = name.trim();
        this.genericName = genericName.trim();
        this.category = category.trim();
        this.price = price;
        this.quantity = quantity;
        this.reorderLevel = reorderLevel;
        this.expiryDate = expiryDate;
    }
    
    // Getters 
    @Override
    public String getId() { return id; }
    public String getName() { return name; }
    public String getGenericName() { return genericName; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public int getReorderLevel() { return reorderLevel; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public List<String> getContraindications() {
        return Collections.unmodifiableList(contraindications);
    }
    
    // Setters
    public void setName(String name) throws ValidationException {
        Validator.requireNotEmpty(name, "Medicine name");
        this.name = name.trim();
    }

    public void setGenericName(String genericName) throws ValidationException {
        Validator.requireNotEmpty(genericName, "Generic name");
        this.genericName = genericName.trim();
    }

    public void setCategory(String category) throws ValidationException {
        Validator.requireNotEmpty(category, "Category");
        this.category = category.trim();
    }

    public void setPrice(double price) throws ValidationException {
        Validator.validateNonNegative(price, "Price");
        this.price = price;
    }

    public void setQuantity(int quantity) throws ValidationException {
        Validator.validateNonNegative(quantity, "Quantity");
        this.quantity = quantity;
    }

    public void setReorderLevel(int reorderLevel) throws ValidationException {
        Validator.validateNonNegative(reorderLevel, "Reorder level");
        this.reorderLevel = reorderLevel;
    }

    public void setExpiryDate(LocalDate expiryDate) throws ValidationException {
        if (expiryDate == null) {
            throw new ValidationException("Expiry date is required");
        }
        this.expiryDate = expiryDate;
    }

    public void setContraindications(List<String> items) throws ValidationException {
        List<String> cleaned = new ArrayList<>();
        if (items != null) {
            for (String item : items) {
                Validator.requireNotEmpty(item, "Contraindication");
                if (item.contains(LIST_SEPARATOR) || item.contains("|")) {
                    throw new ValidationException("Contraindication must not contain ; or |");
                }
                cleaned.add(item.trim());
            }
        }
        contraindications.clear();
        contraindications.addAll(cleaned);
    }
    
    // Extra Methods
    public boolean isExpired() {
        return expiryDate.isBefore(LocalDate.now());
    }

    public boolean isLowStock() {
        return quantity <= reorderLevel;
    }
    
    public void reduceStock(int q) throws OutOfStockException, ValidationException {
        if (q <= 0) {
            throw new ValidationException("Quantity to reduce must be greater than 0");
        }
        if (q > quantity) {
            throw new OutOfStockException(id, q, quantity);
        }
        quantity -= q;
    }
    
    public void addStock(int q) throws ValidationException {
        if (q <= 0) {
            throw new ValidationException("Quantity to add must be greater than 0");
        }
        quantity += q;
    }
    
    @Override
    public String toCsv() {
        return String.join(",",
                id, name, genericName, category,
                String.valueOf(price), String.valueOf(quantity), String.valueOf(reorderLevel),
                expiryDate.toString(),
                String.join(LIST_SEPARATOR, contraindications));
    }
    
    public static Medicine fromCsv(String line) {
        try {
            String[] f = line.split(",", -1); 
            if (f.length != 9) {
                throw new ValidationException("Expected 9 fields but found " + f.length);
            }
            Medicine m = new Medicine(
                    f[0], f[1], f[2], f[3],
                    Validator.parseDouble(f[4], "Price"),
                    Validator.parseInt(f[5], "Quantity"),
                    Validator.parseInt(f[6], "Reorder level"),
                    Validator.parseDate(f[7], "Expiry date"));
            if (!f[8].trim().isEmpty()) {
                m.setContraindications(List.of(f[8].split(LIST_SEPARATOR)));
            }
            return m;
        } catch (ValidationException e) {
            throw new IllegalArgumentException("Bad medicine line: " + e.getMessage(), e);
        }
    }
    
    @Override
    public String toString() {
        return this.name + " (" + this.genericName + ")";
    }
    
}
