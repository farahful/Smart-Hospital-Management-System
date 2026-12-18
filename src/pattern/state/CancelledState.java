package pattern.state;


/** Cancelled before anything was given. Final: it refuses every request. */
final class CancelledState extends AbstractPrescriptionState {

    static final CancelledState INSTANCE = new CancelledState();

    private CancelledState() { super("CANCELLED", "cancelled"); }
}
