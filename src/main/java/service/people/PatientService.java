package service.people;

import exception.DuplicateRecordException;
import exception.HospitalException;
import exception.InvalidOperationException;
import exception.RecordNotFoundException;
import exception.ValidationException;
import io.Repository;
import model.people.Patient;
import service.clinic.AppointmentService;
import util.IdGenerator;

import java.util.*;

public class PatientService {

    private Repository<Patient> patientRepo;
    private IdGenerator IdGenerator;
    private AppointmentService appointmentService;  

    public PatientService(Repository<Patient> repo, IdGenerator gen){
        this.patientRepo = repo;
        this.IdGenerator = gen;
        this.appointmentService = null;
    }
    
    public void setAppointmentService(AppointmentService as){
        this.appointmentService = as;
    }
    
    public Patient registerPatient(Patient p) throws HospitalException {

        if(p == null){
            throw new ValidationException("Patient cannot be null");
        }

        for(Patient patient : patientRepo.findAll()){
            if(patient.getPhone().equals(p.getPhone())){
                throw new DuplicateRecordException("Patient", patient.getId());
            }
        }

        String id = nextId();

        patientRepo.add(p);

        return p;        
    }
    
    public void updatePatient(Patient p) throws HospitalException {

        if(p == null){
            throw new ValidationException("Patient cannot be null");
        }

        for(Patient patient : patientRepo.findAll()){
            if(patient.getPhone().equals(p.getPhone()) && !patient.getId().equals(p.getId())){
                throw new DuplicateRecordException("Patient", patient.getId());
            }
        }

        patientRepo.update(p);
    }    
    
    public void deletePatient(String id) throws HospitalException {

        Patient patient = findById(id);

        if(patient == null){
            throw new RecordNotFoundException("Patient", id);
        }
        if (appointmentService != null && !appointmentService.getByPatient(id).isEmpty()) {
           throw new InvalidOperationException("Cannot delete a patient who has appointments");
        }
    
        if(appointmentService != null && appointmentService.hasActiveAppointments(id)){
            throw new InvalidOperationException("Cannot delete a patient with active appointments");
        }

        patientRepo.delete(id);
    }  
    
    public Patient findById(String id){
        return patientRepo.findById(id);
    }  
    
    public List<Patient> search(String keyword){
        
        List<Patient> result = new ArrayList<>();

        if(keyword == null){
            return result;
        }

        String key = keyword.toLowerCase();

        for(Patient p : patientRepo.findAll()){
            if(p.getId().toLowerCase().contains(key) ||
               p.getFullName().toLowerCase().contains(key) ||
               p.getPhone().toLowerCase().contains(key)){
                result.add(p);
            }
        }    
        return result;    
    }  
    
    public List<Patient> getAll(){
        return new ArrayList<>(patientRepo.findAll()); 
    }  
    
    public String nextId(){
    return IdGenerator.nextId("PAT");
    }
}
