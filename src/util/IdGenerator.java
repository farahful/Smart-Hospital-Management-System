package util;

import java.util.*;

public class IdGenerator {
    private Map<String,Integer> counters;

    public IdGenerator(Map<String,Integer>startValue){
        counters = new HashMap<>(startValue);
    }

    public synchronized String nextId(String prefix){
        
        int next = counters.getOrDefault(prefix,0)+1;
        counters.put(prefix,next);

        return prefix + "-" +String.format("%03d",next);
    }

    public synchronized void register(String id){
        
        String []parts = id.split("-");
        
        if(parts.length!=2){
            return;
        }
        
        String prefix = parts[0];
        int number = Integer.parseInt(parts[1]);

        if(number > counters.getOrDefault(prefix, 0)) {
            counters.put(prefix, number);
        }
    }    
}
