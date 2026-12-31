package service.people;

import exception.HospitalException;
import exception.InvalidOperationException;
import exception.ValidationException;
import model.staff.Doctor;
import model.staff.Role;
import model.staff.Worker;
import service.clinic.AppointmentService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DoctorService {

    private WorkerService workerService;
    private DepartmentService departmentService;
    private AppointmentService appointmentService;  //(set later, same reason as PatientService)

    public DoctorService(WorkerService ws, DepartmentService ds) {
        this.workerService = ws;
        this.departmentService = ds;
    }

    public void setAppointmentService(AppointmentService as) {
        this.appointmentService = as;
    }

    public Doctor addDoctor(Map<String,String> data) throws HospitalException {

        String departmentId = data.get("departmentId");

        if (departmentId == null || departmentService.findById(departmentId) == null) {
            throw new ValidationException("Department does not exist");
        }
        Worker w = workerService.addWorker(Role.DOCTOR, data);
        return (Doctor) w;
    }

    public void updateDoctor(Doctor d) throws HospitalException {
        
        if (d == null || findDoctor(d.getId()) == null) {
            throw new ValidationException("Doctor not found");
        }

        if (departmentService.findById(d.getDepartmentId()) == null) {
            throw new ValidationException("Department does not exist");
        }

        workerService.updateWorker(d);
    }

    public void deactivateDoctor(String id) throws HospitalException {
        Doctor d = findDoctor(id);
        if(d == null) {
            throw new ValidationException("Doctor not found");
        }

        if(appointmentService == null) {
            throw new InvalidOperationException("Appointment service is not set");
        }

        if(appointmentService.hasFutureAppointments(id)) {
            throw new InvalidOperationException(
                    "Cannot deactivate a doctor with future appointments");
        }
        d.setActive(false);
        workerService.updateWorker(d);
    } 

    public Doctor findDoctor(String id){
        
        Worker w = workerService.findById(id);

        if (w instanceof Doctor) {
            return (Doctor) w;
        }
        return null;
    }  

    public Doctor findById(String id) {
        return findDoctor(id);
    }

    public boolean isAvailableNow(String id) {
        Doctor d = findDoctor(id);
        return d != null && d.isActive() && d.isAvailable(LocalDate.now(), LocalTime.now());
    }

    public List<Doctor> getAllDoctors(){
        
        List<Doctor> doctors = new ArrayList<>();

        for (Worker w : workerService.findByRole(Role.DOCTOR)) {
            doctors.add((Doctor) w);
        }
        return doctors;        
    }

    public List<Doctor> findBySpecialization(String s){
        
        List<Doctor> result = new ArrayList<>();
    
        for (Doctor d : getAllDoctors()) {
            if (d.getSpecialization().equalsIgnoreCase(s)) {
                result.add(d);
            }
        }
        return result;
    }  

    public List<Doctor> findByDepartment(String deptId){
        
        List<Doctor> result = new ArrayList<>();

        for (Doctor d : getAllDoctors()) {
            if (d.getDepartmentId().equals(deptId)) {
                result.add(d);
            }
        }
        return result;        
    }

    public List<Doctor> getAvailableDoctors(LocalDate d, LocalTime t){
        
        List<Doctor> result = new ArrayList<>();

        for (Doctor doctor : getAllDoctors()) {
            if (doctor.isActive() && doctor.isAvailable(d, t)) {
                result.add(doctor);
            }
        }
        return result;
    } 
    public void activateDoctor(String id) throws HospitalException {

        Doctor d = findDoctor(id);

        if (d == null) {
            throw new ValidationException("Doctor not found");
        }

        d.setActive(true);
        updateDoctor(d);
    }
}