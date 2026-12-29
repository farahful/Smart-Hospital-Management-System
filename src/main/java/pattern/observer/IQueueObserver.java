package pattern.observer;

import model.clinic.QueueTicket;

import java.util.List;

public interface IQueueObserver {
    void onQueueChanged(String doctorId,List<QueueTicket>waiting);
    
}
