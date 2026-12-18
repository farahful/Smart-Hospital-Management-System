package exception;

public class DuplicateRecordException extends HospitalException {

    private String entityName;
    private String id;

    public DuplicateRecordException(String entityName, String id) {
        super(entityName + " " + id + " already exists");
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