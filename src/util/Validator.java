public class Validator{
public static void validateMedicine(String name, double price, int qty, int reorder, LocalDate expiry)
        throws ValidationException {
    requireNotEmpty(name, "Medicine name");
    validateNonNegative(price, "Price");
    if (qty < 0) {
        throw new ValidationException("Quantity cannot be negative");
    }
    if (reorder < 0) {
        throw new ValidationException("Reorder level cannot be negative");
    }
    if (expiry == null) {
        throw new ValidationException("Expiry date is required");
    }
    if (!expiry.isAfter(LocalDate.now())) {
        throw new ValidationException("Expired medicine cannot be added: the expiry date must be after today");
    }
}

public static void validateDateRange(LocalDate from, LocalDate to) throws ValidationException {
    if (from == null || to == null) {
        throw new ValidationException("Both dates are required");
    }
    if (from.isAfter(to)) {
        throw new ValidationException("The From date must not be after the To date");
    }
}

public static void validateDosage(String dosage, String frequency, int days, int quantity)
        throws ValidationException {
    requireNotEmpty(dosage, "Dosage");
    requireNotEmpty(frequency, "Frequency");
    if (days <= 0) {
        throw new ValidationException("Duration must be at least 1 day");
    }
    if (quantity <= 0) {
        throw new ValidationException("Quantity must be greater than zero");
    }
}
}