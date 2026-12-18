package model.clinic;

import exception.ValidationException;
import util.Validator;

public class VitalSigns {
    private double temperature;
    private int systolic,diastolic;
    private int heartRate;
    private double weightKg,heightCm;

    public VitalSigns(double temp, int systolic, int diastolic, int heartRate, double weightKg, double heightCm) throws ValidationException {
        Validator.validateVitals(temp, systolic, diastolic, heartRate, weightKg, heightCm);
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
        return this.temperature>38||
               this.systolic>130||
                this.diastolic>90||
                this.heartRate>120;
              
    }
    public String toCsv(){
            return temperature + "|" + systolic + "|" + diastolic + "|"
            + heartRate + "|" + weightKg + "|" + heightCm;
    }
    
    public static VitalSigns fromCsv(String text){
        try {
            String[] p = text.split("\\|");
            if (p.length != 6) {
                throw new IllegalArgumentException("Bad Vitals line: " + text);
            }
            return new Builder()
                    .temperature(Validator.parseDouble(p[0], "Temperature"))
                    .bloodPressure(Validator.parseInt(p[1], "Systolic"),
                            Validator.parseInt(p[2], "Diastolic"))
                    .heartRate(Validator.parseInt(p[3], "Heart rate"))
                    .weightKg(Validator.parseDouble(p[4], "Weight"))
                    .heightCm(Validator.parseDouble(p[5], "Height"))
                    .build();
        } catch (Exception e) {
            throw new IllegalArgumentException("Bad Vitals line: " + e.getMessage(), e);
        }
    }
    
    
    
    
    public static class Builder {

    private double temperature;
    private int systolic;
    private int diastolic;
    private int heartRate;
    private double weightKg;
    private double heightCm;

    public Builder temperature(double temp) {
        this.temperature = temp;
        return this;
    }

    public Builder bloodPressure(int systolic, int diastolic) {
        this.systolic = systolic;
        this.diastolic = diastolic;
        return this;
    }

    public Builder heartRate(int hr) {
        this.heartRate = hr;
        return this;
    }

    public Builder weightKg(double w) {
        this.weightKg = w;
        return this;
    }

    public Builder heightCm(double h) {
        this.heightCm = h;
        return this;
    }

    public VitalSigns build() throws ValidationException {
        return new VitalSigns(temperature, systolic, diastolic,
                heartRate, weightKg, heightCm);
    }
}

    
}
