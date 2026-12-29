package pattern.state;

import exception.InvalidOperationException;
import exception.ValidationException;
import model.pharmacy.Prescription;

public interface PrescriptionState {

    PrescriptionState PENDING = PendingState.INSTANCE;
    PrescriptionState PARTIALLY_DISPENSED = PartiallyDispensedState.INSTANCE;
    PrescriptionState DISPENSED = DispensedState.INSTANCE;
    PrescriptionState CANCELLED = CancelledState.INSTANCE;

    // name in text file 
    String getName();

    // readable form partially dispensed
    String getLabel();

    //True while medicine is still waiting to be given (PENDING or PARTIALLY_DISPENSED).
    boolean isOpen();

    // True if items may still be added to or removed from the prescription. 
    boolean canEditItems();

    void cancel(Prescription p) throws InvalidOperationException;
    void dispensePartially(Prescription p) throws InvalidOperationException;
    void dispenseAll(Prescription p) throws InvalidOperationException;
    
    static PrescriptionState fromName(String name) throws ValidationException {
        if (name != null) {
            switch (name.trim()) {
                case "PENDING":             return PENDING;
                case "PARTIALLY_DISPENSED": return PARTIALLY_DISPENSED;
                case "DISPENSED":           return DISPENSED;
                case "CANCELLED":           return CANCELLED;
                default:                    break;
            }
        }
        throw new ValidationException("Unknown prescription status: " + name);
    }
}
