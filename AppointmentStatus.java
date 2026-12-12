/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package com.mycompany.finalproject;


public enum AppointmentStatus {
    SCHEDULED,
    CONFIRMED,
    CHECKED_IN,
    IN_CONSULTATION,
    COMPLETED,
    CANCELLED,
    NO_SHOW;
    public boolean canTransitionTo(AppointmentStatus next){
          return switch (this) {
            case  SCHEDULED  -> next == CONFIRMED|| next==CHECKED_IN||
                  next==CANCELLED|| next==NO_SHOW;
            case CONFIRMED -> next == CHECKED_IN || next == CANCELLED||
                  next==NO_SHOW;
                
            case CHECKED_IN -> next == IN_CONSULTATION || next == CANCELLED;
            case IN_CONSULTATION -> next==COMPLETED;
            case CANCELLED -> false;
            case NO_SHOW -> false;
            case COMPLETED ->false;
                
        };
    }
    
    public boolean isFinal() {
    return this == COMPLETED || this == CANCELLED || this == NO_SHOW;
}
    
    
    
    
    
    
}

