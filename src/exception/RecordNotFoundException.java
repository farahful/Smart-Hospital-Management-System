package exception;

public class RecordNotFoundException extends HospitalException {
    private final String entityName;
    private final String id;

    public RecordNotFoundException(String entityName, String id) {
        super(entityName + " " + id + " not found.");
        this.entityName = entityName;
        this.id = id;
    }

    public String getEntityName() {
        return entityName;
    }
    public String getId() {
        return id;
    }
}