package exception;

// thrown when an action is not allowed in current state (i.e. paying a cancelled bill)
public class InvalidOperationException extends HospitalException {
    private final String operation;

    public InvalidOperationException(String message) {
        this("", message);
    }
    public InvalidOperationException (String operation, String reason) {
        super(reason);
        this.operation = operation;
    }

    public String getOperation() {
        return operation;
    }
}
