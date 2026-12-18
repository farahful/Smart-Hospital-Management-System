package model.pharmacy;

import exception.ValidationException;
import util.Validator;

 // CSV text of one item (parts separated with '|'; Prescription separates items with ';'):
 // medicineId|name|unitPrice|dosage|frequency|days|qty|dispensed              (no instructions)
 // medicineId|name|unitPrice|dosage|frequency|days|qty|dispensed|instructions (with instructions)
 // e.g. MED-001|Panadol|25.5|500mg|3/day|5|15|false

// Rosheta ll dawa wahed 
public class PrescriptionItem {
    
    // Variables 
    private static final String PART_SEPARATOR = "|";
    private static final String ITEM_SEPARATOR = ";";
    private final String medicineId;
    private final String medicineName;
    private final double unitPrice;        
    private final String dosage;         
    private final String frequency;       
    private final int durationDays;       
    private final int quantity;         
    private String instructions = "";      
    private boolean dispensed = false;      
    
    
    // Constructor
    public PrescriptionItem(String medicineId, String medicineName, double unitPrice,
                            String dosage, String frequency, int durationDays, int quantity)
            throws ValidationException {
        checkText(medicineId, "Medicine id");
        checkText(medicineName, "Medicine name");
        Validator.validateNonNegative(unitPrice, "Unit price");
        Validator.validateDosage(dosage, frequency, durationDays, quantity);
        checkText(dosage, "Dosage");
        checkText(frequency, "Frequency");
        this.medicineId = medicineId.trim();
        this.medicineName = medicineName.trim();
        this.unitPrice = unitPrice;
        this.dosage = dosage.trim();
        this.frequency = frequency.trim();
        this.durationDays = durationDays;
        this.quantity = quantity;
     }
     
     // Getters
    public String getMedicineId() { return medicineId; }
    public String getMedicineName() { return medicineName; }
    public double getUnitPrice() { return unitPrice; }
    public String getDosage() { return dosage; }
    public String getFrequency() { return frequency; }
    public int getDurationDays() { return durationDays; }
    public int getQuantity() { return quantity; }
    public String getInstructions() { return instructions; }
    public boolean isDispensed() { return dispensed; }
    
    // Setters
    public void setDispensed(boolean dispensed) {
        this.dispensed = dispensed;
    }
    
    public void setInstructions(String instructions) throws ValidationException {
        String text = (instructions == null) ? "" : instructions.trim();
        if (!text.isEmpty()) {
            checkText(text, "Instructions");
        }
        this.instructions = text;
    }
    
    // Calculations
    public double getSubtotal() {
        return unitPrice * quantity;
    }
    
    // File
    public String toCsv() {
        String csv = String.join(PART_SEPARATOR,
                medicineId, medicineName, String.valueOf(unitPrice),
                dosage, frequency,
                String.valueOf(durationDays), String.valueOf(quantity),
                String.valueOf(dispensed));
        return instructions.isEmpty() ? csv : csv + PART_SEPARATOR + instructions;
    }
    
    public static PrescriptionItem fromCsv(String text) {
        try {
            String[] f = text.split("\\|", -1);         
            if (f.length != 8 && f.length != 9) {
                throw new ValidationException("Expected 8 or 9 parts but found " + f.length);
            }
            PrescriptionItem item = new PrescriptionItem(
                    f[0], f[1],
                    Validator.parseDouble(f[2], "Unit price"),
                    f[3], f[4],
                    Validator.parseInt(f[5], "Duration days"),
                    Validator.parseInt(f[6], "Quantity"));
            item.setDispensed(parseBoolean(f[7]));
            if (f.length == 9) {
                item.setInstructions(f[8]);
            }
            return item;
        } catch (ValidationException e) {
            throw new IllegalArgumentException("Bad prescription item: " + e.getMessage(), e);
        }
    }
    
    private static void checkText(String value, String fieldName) throws ValidationException {
        Validator.requireNotEmpty(value, fieldName);       
        if (value.contains(PART_SEPARATOR) || value.contains(ITEM_SEPARATOR)) {
            throw new ValidationException(fieldName + " must not contain | or ;");
        }
    }

   
    private static boolean parseBoolean(String text) throws ValidationException {
        if (text.equalsIgnoreCase("true")) return true;
        if (text.equalsIgnoreCase("false")) return false;
        throw new ValidationException("Dispensed must be true or false");
    }

    @Override
    public String toString() {
        return medicineName + " x" + quantity;
    }

}
