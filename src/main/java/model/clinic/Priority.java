package model.clinic;


/**
 *
 * @author haysha
 */
public enum Priority {
    EMERGENCY,
    URGENT,
    NORMAL;
    public int getRank(){
        return switch (this) {
            case EMERGENCY -> 0;
            case URGENT    -> 1;
            case NORMAL    -> 2;
        };
    }
    
}
