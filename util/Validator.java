package util;

import exception.ValidationException;
import java.time.LocalDate;
import java.time.LocalTime;

public class Validator  {

   

  public static void validateAppointmentDate(LocalDate d, LocalTime t) {
    if (d == null || t == null) {
        throw new ValidationException("Date and time are required");
    }
    if (d.isBefore(LocalDate.now())) {
        throw new ValidationException("Appointment date cannot be in the past");
    }
    if (t.isBefore(LocalTime.of(9, 0)) || t.isAfter(LocalTime.of(16, 30))
            || t.getMinute() % 30 != 0 ) {
        throw new ValidationException("Time must be 09:00-16:30 in 30-minute steps");
    }
}
  public static void validateVitals(double temp,int sys,int dia,int hr,double w,double h){
      if(temp<30 || temp >45){
          throw new ValidationException("Temperature Must be between 30 and 45");
      }
      if(sys<120 || sys>180){
          throw new ValidationException("Systolic must be between 120 and 180");
      }
      if(dia<80 || dia>120){
          throw new ValidationException("Diastolic must be between 80 and 120");
      }
      if(hr<60 || hr>250){
          throw new ValidationException("Heart rate must be between 60 to 250");
      }
      if(w<0.212||w>620){
          throw new ValidationException("Weight must be between 212Gm and 620 Kg ");
      }
      if(h<50 || h>251){
          throw new ValidationException("Hieght must be between 50 Cm and 251Cm");
      }
      
  }
         public static void validateSelection(int selectedRow) throws ValidationException {
        if (selectedRow < 0) {
            throw new ValidationException("Please select a row first");
        }
    }
         
}
