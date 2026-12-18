package service.people;

import exception.AuthenticationException;
import model.staff.Administrator;
import model.staff.Role;
import model.staff.Worker;

import java.util.*;

public class AuthService {

    private WorkerService workerService;
    private Worker currentWorker;                
    private Map<String,Integer> failedAttempts;  
    private static final int MAX_ATTEMPTS = 3;

    public AuthService(WorkerService ws){
        
        this.workerService = ws;
        this.currentWorker = null;
        this.failedAttempts = new HashMap<>();
    }

    public Worker login(String username, String password)throws AuthenticationException{

        if(username == null || password == null ||username.trim().isEmpty() ||password.trim().isEmpty()){
            throw new AuthenticationException("Wrong username or password");
        }

        String key = username.trim().toLowerCase();

        if(isLocked(username)){
            throw new AuthenticationException("Account locked");
        }

        Worker worker = workerService.findByUsername(username);

        if(worker == null || !worker.checkPassword(password) || !worker.isActive()){
            failedAttempts.put(key, failedAttempts.getOrDefault(key, 0) + 1);

            if(isLocked(username)){
                throw new AuthenticationException("Account locked");
            }

            throw new AuthenticationException("Wrong username or password");
        }

        failedAttempts.remove(key);
        currentWorker = worker;

        return currentWorker;
    }  
    
    public void logout(){
        currentWorker = null;
    }
    
    public Worker getCurrentWorker(){
        return currentWorker;
    }
    
    public boolean hasPermission(String panelName){
        return currentWorker != null && currentWorker.getRole().canAccess(panelName);
    } 
    
    public boolean isLocked(String username){
        
        if(username == null||username.trim().isEmpty()){
            return false;
        }

        String key = username.trim().toLowerCase();
        return failedAttempts.getOrDefault(key, 0) >= MAX_ATTEMPTS;        
    }
    
    public void unlock(String username) throws AuthenticationException {
                
        if(currentWorker == null || currentWorker.getRole() != Role.ADMIN){
            throw new AuthenticationException("Only an Administrator can unlock accounts");
        }

        if(username == null){
            throw new AuthenticationException("Invalid username");
        }

        failedAttempts.remove(username.trim().toLowerCase());
    } 
}
