package pattern.state;

import exception.InvalidOperationException;
import model.pharmacy.Prescription;

/** Everything was given to the patient. Final: nothing can change any more. */
final class DispensedState extends AbstractPrescriptionState {

    static final DispensedState INSTANCE = new DispensedState();

    private DispensedState() { super("DISPENSED", "dispensed"); }

    @Override
    public void dispensePartially(Prescription p) throws InvalidOperationException {
        throw alreadyDispensed();
    }

    @Override
    public void dispenseAll(Prescription p) throws InvalidOperationException {
        throw alreadyDispensed();
    }

    private InvalidOperationException alreadyDispensed() {
        return new InvalidOperationException("dispense", "This prescription was already dispensed");
    }
}
