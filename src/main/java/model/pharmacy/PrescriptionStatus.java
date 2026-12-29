package model.pharmacy;


// Class for status of el fatora "will be state pattern"
public enum PrescriptionStatus {
    PENDING,
    PARTIALLY_DISPENSED,
    DISPENSED,
    CANCELLED;

    /** @return true if a prescription in this status may move to {@code next} */
    public boolean canTransitionTo(PrescriptionStatus next) {
        if (next == null) {
            return false;
        }
        return switch (this) {
            case PENDING             -> next == PARTIALLY_DISPENSED
                                     || next == DISPENSED
                                     || next == CANCELLED;
            case PARTIALLY_DISPENSED -> next == DISPENSED;
            case DISPENSED, CANCELLED -> false;     // final states
        };
    }
}
