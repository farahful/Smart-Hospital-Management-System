package service.people;

import exception.HospitalException;
import exception.ValidationException;
import io.Repository;
import model.staff.Administrator;
import model.staff.Role;
import model.staff.Worker;
import pattern.factory.WorkerFactory;

import java.util.*;

public class WorkerService {

    private Repository<Worker> workerRepo;
    private WorkerFactory factory;
    private AuthService authService;

    public WorkerService(Repository<Worker> repo, WorkerFactory factory) throws HospitalException {
       
        this.workerRepo = repo;
        this.factory = factory;

        if(workerRepo.findAll().isEmpty()){

            Map<String,String> data = new HashMap<>();

            data.put("fullName", "System Administrator");
            data.put("age", "30");
            data.put("gender", "Male");
            data.put("phone", "01000000000");
            data.put("email", "");
            data.put("username", "admin");
            data.put("password", "admin123");
            data.put("salary", "0");
            data.put("hireDate", java.time.LocalDate.now().toString());

            Worker admin = factory.createWorker(Role.ADMIN, data);
            workerRepo.add(admin);
        }
    }  

    public void setAuthService(AuthService authService){
        this.authService = authService;
    }

    public Worker addWorker(Role role, Map<String,String> data) throws HospitalException {
        String username = data.get("username");

        if(findByUsername(username) != null){
            throw new ValidationException("Username already exists");
        }

        Worker worker = factory.createWorker(role, data);

        workerRepo.add(worker);

        return worker;
    }
    
    public void updateWorker(Worker w) throws HospitalException {

        if(w == null){
            throw new ValidationException("Worker is required");
        }

        Worker existing = findById(w.getId());

        if(existing == null){
            throw new ValidationException("Worker not found");
        }

        Worker duplicate = findByUsername(w.getUsername());

        if(duplicate != null && !duplicate.getId().equals(w.getId())){
            throw new ValidationException("Username already exists");
        }

        workerRepo.update(w);
    }

    public void deleteWorker(String id) throws HospitalException {

        Worker worker = findById(id);

        if(worker == null){
            throw new ValidationException("Worker not found");
        }
        if (worker.getRole() == Role.DOCTOR) {
           throw new ValidationException("Doctors cannot be deleted; deactivate them instead");
        }

        if(worker.getRole() == Role.ADMIN && findByRole(Role.ADMIN).size() == 1){
            throw new ValidationException("Cannot delete the last Administrator");
        }

        if(authService != null && authService.getCurrentWorker() != null &&
           authService.getCurrentWorker().getId().equals(id)){
            throw new ValidationException("Cannot delete the logged-in worker");
        }

        workerRepo.delete(id);
    } 

    public Worker findById(String id){

        return workerRepo.findById(id);
    }  

    public Worker findByUsername(String username){
                
        if(username == null||username.trim().isEmpty()){
            return null;
        }

        for(Worker worker : workerRepo.findAll()){

            if(worker.getUsername().equalsIgnoreCase(username)){
                return worker;
            }
        }

        return null;
    }  
    
    public List<Worker> findByRole(Role role){
        
        List<Worker> result = new ArrayList<>();

        for(Worker worker : workerRepo.findAll()){

            if(worker.getRole() == role){
                result.add(worker);
            }
        }
        return result;
    }  
    
    public List<Worker> search(String keyword){

        List<Worker> result = new ArrayList<>();

        if(keyword == null || keyword.trim().isEmpty()){
            return result;
        }

        keyword = keyword.trim().toLowerCase();

        for(Worker worker : workerRepo.findAll()){

            if(worker.getId().toLowerCase().contains(keyword) ||
               worker.getFullName().toLowerCase().contains(keyword) ||
               worker.getUsername().toLowerCase().contains(keyword)){

                result.add(worker);
            }
        }

        return result;
    }

    public List<Worker> getAll(){
    
        return new ArrayList<>(workerRepo.findAll());
    }
}
