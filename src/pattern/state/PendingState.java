package pattern.state;

import exception.InvalidOperationException;
import model.pharmacy.Prescription;

/** Written by the doctor, nothing given to the patient yet. Everything is still allowed. */
final class PendingState extends AbstractPrescriptionState {

    static final PendingState INSTANCE = new PendingState();

    private PendingState() { super("PENDING", "pending"); }

    @Override
    public boolean isOpen() { return true; }

    @Override
    public boolean canEditItems() { return true; }

    @Override
    public void cancel(Prescription p) throws InvalidOperationException {
        p.setState(PrescriptionState.CANCELLED);
    }

    @Override
    public void dispensePartially(Prescription p) throws InvalidOperationException {
        p.setState(PrescriptionState.PARTIALLY_DISPENSED);
    }

    @Override
    public void dispenseAll(Prescription p) throws InvalidOperationException {
        p.setState(PrescriptionState.DISPENSED);
    }
}
