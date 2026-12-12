/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package com.mycompany.finalproject;


public enum TicketStatus {
    WAITING,
    CALLED,
    IN_CONSULTATION,
    DONE,
    LEFT;
    public boolean canTransitionTo(TicketStatus next){
        return switch (this) {
            case WAITING  -> next == CALLED|| next==LEFT;
            case CALLED -> next == IN_CONSULTATION || next == WAITING||next==LEFT;
            case IN_CONSULTATION -> next==DONE;
            case DONE -> false;
            case LEFT->false;
           
                
        };
    }
    
}
