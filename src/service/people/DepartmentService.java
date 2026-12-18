package service;

import java.util.*;
import model.*;
import util.*;;
import exception.*;
public class DepartmentService {

    private Repository<Department> deptRepo;
    private WorkerService workerService;
    private IdGenerator idGenerator;

    public DepartmentService(Repository<Department> repo, WorkerService ws) throws ValidationException{
        
        this.deptRepo = repo;
        this.workerService = ws;
        this.idGenerator = gen;

        if (deptRepo.findAll().isEmpty()) {
            seedDefaults();
        }
    }  
    
    private void seedDefaults() throws ValidationException{
        deptRepo.add(new Department(idGenerator.nextId("DEP"),"General Medicine", "Building A", null));

        deptRepo.add(new Department(idGenerator.nextId("DEP"),"Cardiology", "Building B", null));

        deptRepo.add(new Department(idGenerator.nextId("DEP"),"Pediatrics", "Building C", null));

        deptRepo.add(new Department(idGenerator.nextId("DEP"),"Orthopedics", "Building D", null));

        deptRepo.add(new Department(idGenerator.nextId("DEP"),"Emergency", "Ground Floor", null));
    }  
    
    public Department addDepartment(String name, String location)throws ValidationException{

        Validator.validateDepartmentName(name, getAll());
        Department d = new Department(idGenerator.nextId("DEP"), name, location, null);
        deptRepo.add(d);
        return d;
    }  
    
    public void updateDepartment(Department d) throws ValidationException{

        if (d == null || findById(d.getId()) == null) {
            throw new ValidationException("Department not found");
        }
        for (Department existing : getAll()) {
            if (!existing.getId().equals(d.getId())
                    && existing.getName().equalsIgnoreCase(d.getName())) {
                throw new ValidationException("Department name already exists");
            }
        }
        if (d.getHeadDoctorId() != null && !d.getHeadDoctorId().isEmpty()) {
            Worker w = workerService.findById(d.getHeadDoctorId());

            if (!(w instanceof Doctor)
                    || !((Doctor) w).getDepartmentId().equals(d.getId())) {
                throw new ValidationException(
                        "Head doctor must belong to this department");
            }
        }
        deptRepo.update(d);
    }
    
    public void deleteDepartment(String id) throws ValidationException, InvalidOperationException{
        
        Department d = findById(id);

        if (d == null) {
            throw new ValidationException("Department not found");
        }

        if (getDoctorCount(id) > 0) {
            throw new InvalidOperationException(
                    "Cannot delete a department that has doctors");
        }

        deptRepo.delete(id);
    }
    
    public void assignDoctor(String deptId, String doctorId) throws ValidationException{
        
        Department d = findById(deptId);
        if (d == null) {
            throw new ValidationException("Department not found");
        }

        Worker w = workerService.findById(doctorId);
        if (!(w instanceof Doctor)) {
            throw new ValidationException("Doctor not found");
        }

        Doctor doctor = (Doctor) w;
        doctor.setDepartmentId(deptId);
        workerService.updateWorker(doctor);
    }
    
    public int getDoctorCount(String deptId){
        
        int count = 0;

        for (Worker w : workerService.findByRole(Role.DOCTOR)) {
            Doctor doctor = (Doctor) w;
            if (doctor.getDepartmentId().equals(deptId)) {
                count++;
            }
        }

        return count;        
    }
    
    public Department findById(String id){
        return deptRepo.findById(id);
    }
    
    public List<Department> getAll(){
        return new ArrayList<>(deptRepo.findAll());
    }
}
