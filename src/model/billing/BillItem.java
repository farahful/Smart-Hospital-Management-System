package model.billing;

import exception.HospitalException;
import exception.ValidationException;
import util.Validator;
import java.util.Locale;

// single charge line inside a bill (serialized with | in bills.csv)
public class BillItem {
    private final String description;
    private final String type;
    private final int quantity;
    private final double unitPrice;

    public BillItem(String description, String type, int quantity, double unitPrice) throws ValidationException {
        if (description == null || description.trim().isEmpty()) {
            throw new ValidationException("Description", "Item description is required.");
        }
        // reject CSV/item delimiters so bills.csv never splits into broken columns
        if (description.contains(",") || description.contains("|") || description.contains(";")) {
            throw new ValidationException("Description", "Item description cannot contain commas, pipes, or semicolons.");
        }
        if (!"Consultation".equals(type) && !"Medicine".equals(type) && !"Other".equals(type)) {
            throw new ValidationException("Type", "Item type must be Consultation, Medicine, or Other.");
        }
        if (quantity <= 0) {
            throw new ValidationException("Quantity", "Item quantity must be greater than zero.");
        }
        Validator.validateNonNegative(unitPrice, "Unit price");

        this.description = description.trim();
        this.type = type;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getDescription() { return description; }
    public String getType() { return type; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }

    public double getSubtotal() {
        return quantity * unitPrice;
    }

    // format: description|type|qty|unitPrice
    public String toCsv() {
        return String.format(Locale.US, "%s|%s|%d|%.2f", description, type, quantity, unitPrice);
    }

    public static BillItem fromCsv(String text) {
        try {
            String[] parts = text.split("\\|", -1);
            if (parts.length != 4) {
                throw new ValidationException("Expected 4 fields in BillItem but found " + parts.length);
            }
            int qty = Validator.parseInt(parts[2], "Quantity");
            double price = Validator.parseDouble(parts[3], "Unit price");
            return new BillItem(parts[0], parts[1], qty, price);
        } catch (HospitalException e) {
            throw new IllegalArgumentException("Bad bill item: " + e.getMessage(), e);
        }
    }
}
