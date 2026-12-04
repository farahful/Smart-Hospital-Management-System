package exception;

public class StorageException extends HospitalException {
    private final String fileName;

    public StorageException(String fileName, String message, Throwable cause) {
        super(message, cause);
        this.fileName = fileName;
    }

    public String getFileName() {
        return fileName;
    }
}