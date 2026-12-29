package pattern.state;

import exception.InvalidOperationException;
import model.pharmacy.Prescription;

// Default to false or prescription can be given 
abstract class AbstractPrescriptionState implements PrescriptionState {

    private final String name;
    private final String label;

    AbstractPrescriptionState(String name, String label) {
        this.name = name;
        this.label = label;
    }

    @Override
    public String getName() { return name; }

    @Override
    public String getLabel() { return label; }

    @Override
    public boolean isOpen() { return false; }

    @Override
    public boolean canEditItems() { return false; }

    @Override
    public void cancel(Prescription p) throws InvalidOperationException {
        throw refuse("cancel");
    }

    @Override
    public void dispensePartially(Prescription p) throws InvalidOperationException {
        throw refuse("dispense");
    }

    @Override
    public void dispenseAll(Prescription p) throws InvalidOperationException {
        throw refuse("dispense");
    }

    // Cannot cancel a dispensed prescription
    protected InvalidOperationException refuse(String action) {
        return new InvalidOperationException(action, "Cannot " + action + " a " + label + " prescription");
    }

    @Override
    public String toString() { return name; }
}
