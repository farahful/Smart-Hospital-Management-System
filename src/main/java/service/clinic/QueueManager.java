package service.clinic;

import exception.HospitalException;
import exception.InvalidOperationException;
import exception.RecordNotFoundException;
import io.Repository;
import model.clinic.Priority;
import model.clinic.QueueTicket;
import model.clinic.TicketStatus;
import pattern.observer.IQueueObserver;

import java.util.HashMap;
import java.util.PriorityQueue;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.time.LocalDateTime;
import java.util.Collections;

public class QueueManager {
    private final Repository<QueueTicket> ticketRepo;
    private final Map<String, PriorityQueue<QueueTicket>> queues = new HashMap<>();
    private final List<IQueueObserver> observers = new ArrayList<>();

    public QueueManager(Repository<QueueTicket> ticketRepo) {
        if(ticketRepo==null){
            throw new IllegalArgumentException("Ticket repo Can't be null");
        }
        this.ticketRepo = ticketRepo;
        for (QueueTicket t : ticketRepo.findAll()) {
            syncQueue(t);
        }
        
    }
    public void addObserver(IQueueObserver o){
       
            observers.add(o);
        
    }
    
    public void removeObserver(IQueueObserver o){
        observers.remove(o);
    }
    public QueueTicket enqueue(QueueTicket t)throws HospitalException {
        
        if(t==null){
            throw new IllegalArgumentException("Ticket Can't be null");
        }
        ticketRepo.add(t);
        syncQueue(t);
        notifyObservers(t.getDoctorId());
        return t;
    }
    public void skip(String ticketNo) throws HospitalException {
        QueueTicket t = getTicket(ticketNo);
        t.changeStatus(TicketStatus.WAITING);     
        t.setArrivalTime(LocalDateTime.now());    
        ticketRepo.update(t);
        syncQueue(t);
        notifyObservers(t.getDoctorId());
    }
    public void cancel(String ticketNo) throws HospitalException {
        QueueTicket t = getTicket(ticketNo);
        t.changeStatus(TicketStatus.LEFT); 
        ticketRepo.update(t);
         syncQueue(t);
        notifyObservers(t.getDoctorId());
    }
    public QueueTicket callNext(String doctorId) throws HospitalException {
        if (getCurrent(doctorId) != null) {
            throw new InvalidOperationException("Call next patient",
                    "Finish the current patient before calling the next one");
        }

        List<QueueTicket> waiting = getWaiting(doctorId);

        if (waiting.isEmpty()) {
            throw new InvalidOperationException("Call next patient", "Queue is empty");
        }

        QueueTicket t = waiting.get(0);
        t.changeStatus(TicketStatus.CALLED);
        ticketRepo.update(t);
        syncQueue(t);
        notifyObservers(doctorId);
        return t;
    }
    public void markStatus(String ticketNo,TicketStatus s) throws HospitalException {
        QueueTicket t=getTicket(ticketNo);
        t.changeStatus(s);
        ticketRepo.update(t);
        syncQueue(t);
        notifyObservers(t.getDoctorId());
    }
    public QueueTicket findByNumber(String ticketNo){
        return ticketRepo.findById(ticketNo);
    }
    public List<QueueTicket> getWaiting(String doctorId){
        List<QueueTicket> waiting=new ArrayList<>();
        for(QueueTicket t : ticketRepo.findAll()){
            if(t.getDoctorId().equals((doctorId))&&t.getStatus()==TicketStatus.WAITING){
                waiting.add(t);
        
            }
        }
        Collections.sort(waiting); 
        return waiting;
    }
    public QueueTicket getCurrent(String doctorId){
        for(QueueTicket t : ticketRepo.findAll()){
            if(t.getDoctorId().equals((doctorId))&&(t.getStatus()==TicketStatus.CALLED
                    ||t.getStatus()==TicketStatus.IN_CONSULTATION)){
                return t;
            }}
            return null;
    }
    public int getWaitingCount(){
        int count=0;
        for(QueueTicket t:ticketRepo.findAll()){
            if(t.getStatus()==TicketStatus.WAITING){
                count++;
            }
        }
        return count;
    }
    
    private void notifyObservers(String doctorId) {
        List<QueueTicket> waiting = getWaiting(doctorId);
        for (IQueueObserver o : new ArrayList<>(observers)) {   
            o.onQueueChanged(doctorId, waiting);
        }}
    //helper
    private QueueTicket getTicket(String ticketNo) throws RecordNotFoundException {
        QueueTicket t = ticketRepo.findById(ticketNo);
        if (t == null) throw new RecordNotFoundException("Ticket", ticketNo);
        return t;
    }
      public void setPriority(String ticketNo, Priority p) throws HospitalException {
        QueueTicket t = getTicket(ticketNo);
        t.setPriority(p);                      
        ticketRepo.update(t);
        syncQueue(t);
        notifyObservers(t.getDoctorId());
    }
       private void syncQueue(QueueTicket t) {
        PriorityQueue<QueueTicket> q = queues.computeIfAbsent(t.getDoctorId(), k -> new PriorityQueue<>());
        q.removeIf(x -> x.getTicketNo().equals(t.getTicketNo()));
        if (t.getStatus() == TicketStatus.WAITING || t.getStatus() == TicketStatus.CALLED) {
            q.add(t);
        }
    }
}
