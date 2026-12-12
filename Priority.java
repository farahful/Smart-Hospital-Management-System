/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package com.mycompany.finalproject;

/**
 *
 * @author haysha
 */
public enum Priority {
    EMERGENCY,
    URGENT,
    NORMAL;
    public int getRank(){
        return switch (this) {
            case EMERGENCY -> 0;
            case URGENT    -> 1;
            case NORMAL    -> 2;
        };
    }
    
}
