package pattern.decorator;

import exception.ValidationException;
import model.pharmacy.Medicine;
import service.pharmacy.InventoryService;
import util.Validator;

import java.util.List;
import java.time.LocalDate;

public class PharmacyStockReport implements IReport {

    private final InventoryService inventoryService;

    public PharmacyStockReport(InventoryService inv) {
        this.inventoryService = inv;
    }

    @Override
    public String getTitle() {
        return "Pharmacy Stock";
    }

    // The dates are only checked: the report shows the stock as it is now
    @Override
    public String generate(LocalDate from, LocalDate to) throws ValidationException {
        Validator.validateDateRange(from, to);
        List<Medicine> low = inventoryService.getLowStock();
        List<Medicine> expired = inventoryService.getExpired();
        if (low.isEmpty() && expired.isEmpty()) {
            return "No data for this period";
        }
        StringBuilder text = new StringBuilder("Low stock:\n");
        for (Medicine m : low) {
            text.append(m).append(": ").append(m.getQuantity()).append(" left\n");
        }
        text.append("Expired:\n");
        for (Medicine m : expired) {
            text.append(m).append(": expired on ").append(m.getExpiryDate()).append('\n');
        }
        return text.toString();
    }
}
