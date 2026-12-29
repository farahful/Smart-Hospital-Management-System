package exception;

public class ValidationException extends HospitalException {
    private final String field;

    public ValidationException(String message) {
        this("", message);
    }

    public ValidationException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}