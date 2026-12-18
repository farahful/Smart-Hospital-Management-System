package pattern.state;

import exception.InvalidOperationException;
import model.pharmacy.Prescription;

/** Part of the medicine was given (and billed). It can only be completed, not cancelled. */
final class PartiallyDispensedState extends AbstractPrescriptionState {

    static final PartiallyDispensedState INSTANCE = new PartiallyDispensedState();

    private PartiallyDispensedState() { super("PARTIALLY_DISPENSED", "partially dispensed"); }

    @Override
    public boolean isOpen() { return true; }

    // A second partial dispense is allowed and keeps this state.
    @Override
    public void dispensePartially(Prescription p) throws InvalidOperationException {}

    @Override
    public void dispenseAll(Prescription p) throws InvalidOperationException {
        p.setState(PrescriptionState.DISPENSED);
    }
}
