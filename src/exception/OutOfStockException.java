package exception;


public class OutOfStockException extends HospitalException {

    private final String medicineId;
    private final int requested;
    private final int available;

    public OutOfStockException(String medicineId, int requested, int available) {
        super("Only " + available + " left, " + requested + " requested");
        this.medicineId = medicineId;
        this.requested = requested;
        this.available = available;
    }

    public String getMedicineId() {
        return medicineId;
    }

    public int getRequested() {
        return requested;
    }

    public int getAvailable() {
        return available;
    }
    
    public int getShortage() {
        return requested - available;
    }
}
