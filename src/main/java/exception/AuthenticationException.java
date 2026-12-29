package exception;

public class AuthenticationException extends HospitalException {

    private String reason;

    public AuthenticationException(String reason) {
        super(reason);
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }
}