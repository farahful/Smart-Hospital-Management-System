package model.staff;


public enum Role {
    ADMIN,
    RECEPTIONIST,
    DOCTOR, 
    PHARMACIST,
    ACCOUNTANT;
    
    public String getLabel(){
        switch(this){
            case ADMIN: return "Administrator";
            case RECEPTIONIST: return "Receptionist";
            case DOCTOR: return "Doctor";
            case PHARMACIST: return "Pharmacist";
            case ACCOUNTANT: return "Accountant";
            default: return "";
        }
    }

    public static Role fromString(String s){
        if(s == null || s.trim().isEmpty()){
            throw new IllegalArgumentException("Invalid role!");
        }

        try{
            return Role.valueOf(s.trim().toUpperCase());
        }
        catch(IllegalArgumentException e){
            throw new IllegalArgumentException("Invalid role!");
        }        
    }  
    
    public boolean canAccess(String panelName){
        if(panelName == null){
            return false;
        }

        switch(this){
            case ADMIN:
                return true;

            case RECEPTIONIST:
                return panelName.equals("PATIENTS") ||
                    panelName.equals("APPOINTMENTS") ||
                    panelName.equals("CHECKIN") ||
                    panelName.equals("QUEUE") ||
                    panelName.equals("DIRECTORY");

            case DOCTOR:
                return panelName.equals("QUEUE") ||
                    panelName.equals("CONSULTATION") ||
                    panelName.equals("PRESCRIPTION") ||
                    panelName.equals("DIRECTORY") ||
                    panelName.equals("DASHBOARD");

            case PHARMACIST:
                return panelName.equals("PHARMACY") ||
                    panelName.equals("DIRECTORY");

            case ACCOUNTANT:
                return panelName.equals("BILLING") ||
                    panelName.equals("REPORTS") ||
                    panelName.equals("DASHBOARD");

            default:
                return false;        
        } 
    }
}
