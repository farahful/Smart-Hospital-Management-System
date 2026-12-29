package model.billing;

// lifecycle states for a patient bill, PAID and CANCELLED are final
public enum PaymentStatus {
    UNPAID("Unpaid"),
    PARTIALLY_PAID("Partially Paid"),
    PAID("Paid"),
    CANCELLED("Cancelled");

    private final String label;

    PaymentStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public boolean canTransitionTo(PaymentStatus next) {
        if (next == null) {
            return false;
        }
        return switch (this) {
            case UNPAID -> next == PARTIALLY_PAID || next == PAID || next == CANCELLED;
            case PARTIALLY_PAID -> next == PAID;
            case PAID, CANCELLED -> false;
        };
    }

    public boolean isFinal() {
        return this == PAID || this == CANCELLED;
    }
}