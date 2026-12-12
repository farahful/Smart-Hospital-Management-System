/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.finalproject;

/**
 *
 * @author haysha
 */
public class VitalSigns {
    private double temperature;
    private int systolic,diastolic;
    private int heartRate;
    private double weightKg,heightCm;

    public VitalSigns(double temp, int systolic, int diastolic, int heartRate, double weightKg, double heightCm) {
        Validator.validateVitals(temperature, systolic, diastolic, heartRate, weightKg, heightCm);
        this.temperature = temp;
        this.systolic = systolic;
        this.diastolic = diastolic;
        this.heartRate = heartRate;
        this.weightKg = weightKg;
        this.heightCm = heightCm;
    }

    public double getTemperature() {
        return temperature;
    }

    public int getSystolic() {
        return systolic;
    }

    public int getDiastolic() {
        return diastolic;
    }

    public int getHeartRate() {
        return heartRate;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public double getHeightCm() {
        return heightCm;
    }
    public double getBmi(){
        return this.weightKg/(this.heightCm/100*this.heightCm/100);
    }
    public boolean isAbnormal(){
        return this.temperature>45&&
               this.systolic>130&&
                this.diastolic>90&&
                this.heartRate>120;
              
    }
    public String toCsv(){
            return temperature + "|" + systolic + "|" + diastolic + "|"
            + heartRate + "|" + weightKg + "|" + heightCm;
    }
    
    public static VitalSigns fromCsv(String text){
        String[] p = text.split("\\|");
        if (p.length != 6) {
        throw new ValidationException("Bad Vitals line: " + text);
    }
        VitalSigns v = new VitalSigns(Double.parseDouble(p[0]),   // temperature
            Integer.parseInt(p[1]),   //systolic  
            Integer.parseInt(p[2]),     //diastolic
            Integer.parseInt(p[3]),     //heart rate
            Double.parseDouble(p[4]),   //weight
            Double.parseDouble(p[5])); //height
        return v;
    }
    
}
