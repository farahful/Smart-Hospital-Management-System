package exception;

public class RecordNotFoundException extends HospitalException {

    private String entityName;
    private String id;

    public RecordNotFoundException(String entityName, String id) {
        super(entityName + " " + id + " was not found");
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