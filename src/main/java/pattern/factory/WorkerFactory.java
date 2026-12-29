package pattern.factory;

import exception.ValidationException;
import model.clinic.Consultation;
import model.staff.Accountant;
import model.staff.Administrator;
import model.staff.Doctor;
import model.staff.Pharmacist;
import model.staff.Receptionist;
import model.staff.Role;
import model.staff.Worker;
import util.IdGenerator;
import util.Validator;

import java.util.*;
import java.time.*;

public class WorkerFactory {

    private IdGenerator IdGenerator;

    public WorkerFactory(IdGenerator idGenerator){
        this.IdGenerator = idGenerator;
    }

    public Worker createWorker(Role role, Map<String,String> data)throws ValidationException {
        return createWorker(role, data, null);
    }

    private Worker createWorker(Role role, Map<String,String> data, String existingId)throws ValidationException {

        if (role == null || data == null) {
            throw new ValidationException("Role and worker data are required");
        }

        Validator.validateNewWorker(data);

        String id = existingId == null ? IdGenerator.nextId("WRK") : existingId;

        String fullName = require(data, "fullName");
        int age = Validator.parseInt(require(data, "age"), "Age");
        String gender = require(data, "gender");
        String phone = require(data, "phone");
        String email = data.getOrDefault("email", "");

        String username = require(data, "username");
        String password = require(data, "password");
        double salary = Validator.parseDouble(require(data, "salary"), "Salary");
        LocalDate hireDate = Validator.parseDate(require(data, "hireDate"), "Hire date");

        switch (role) {

            case ADMIN:
                return new Administrator(
                    id, fullName, age, gender, phone, email,
                    username, password, salary, hireDate
                );

            case RECEPTIONIST:
                return new Receptionist(
                    id, fullName, age, gender, phone, email,
                    username, password, salary, hireDate,
                    require(data, "deskNumber")
                );

            case DOCTOR:

                String specialization = require(data, "specialization");
                String departmentId = require(data, "departmentId");

                double consultationFee = Validator.parseDouble(require(data, "consultationFee"), "Consultation fee");

                Set<DayOfWeek> days = new HashSet<>();
                String[] dayNames = require(data, "availableDays").split("\\|");

                try {
                    for (String day : dayNames) {
                        days.add(DayOfWeek.valueOf(day.trim().toUpperCase()));
                    }
                }
                catch (IllegalArgumentException e) {
                    throw new ValidationException("Invalid available day");
                }

                if (days.isEmpty()) {
                    throw new ValidationException("Available days are required");
                }

                LocalTime start = Validator.parseTime(
                    require(data, "workStart"), "Work start"
                );

                LocalTime end = Validator.parseTime(
                    require(data, "workEnd"), "Work end"
                );

                int maxPatients = data.containsKey("maxPatientsPerDay")
                    ? Validator.parseInt(data.get("maxPatientsPerDay"), "Maximum patients") : 20;

                return new Doctor(
                    id, fullName, age, gender, phone, email,
                    username, password, salary, hireDate,
                    specialization, departmentId, consultationFee,
                    days, start, end, maxPatients
                );

            case PHARMACIST:
                return new Pharmacist(
                    id, fullName, age, gender, phone, email,
                    username, password, salary, hireDate,
                    require(data, "licenseNo")
                );

            case ACCOUNTANT:
                return new Accountant(
                    id, fullName, age, gender, phone, email,
                    username, password, salary, hireDate
                );

            default:
                throw new ValidationException("Invalid worker role");
        }
    }

    public Worker fromCsv(String line)throws ValidationException {

        if (line == null || line.trim().isEmpty()) {
            throw new ValidationException("Invalid worker CSV line");
        }

        String[] parts = line.split(",", -1);

        if (parts.length != 13) {
            throw new ValidationException("Invalid worker CSV format");
        }

        try {
            Role role = Role.fromString(parts[0]);

            String id = parts[1];

            if (id.trim().isEmpty()) {
                throw new ValidationException("Worker ID is required");
            }

            if (!parts[11].equalsIgnoreCase("true")&& !parts[11].equalsIgnoreCase("false")) {
                throw new ValidationException("Invalid worker active status");
            }

            Map<String,String> data = new HashMap<>();

            data.put("fullName", parts[2]);
            data.put("age", parts[3]);
            data.put("gender", parts[4]);
            data.put("phone", parts[5]);
            data.put("email", parts[6]);
            data.put("username", parts[7]);
            data.put("password", parts[8]);
            data.put("salary", parts[9]);
            data.put("hireDate", parts[10]);

            String extra = parts[12];

            switch (role) {

                case ADMIN:
                    break;

                case RECEPTIONIST:
                    data.put("deskNumber", extra);
                    break;

                case DOCTOR:

                    String[] doctorData = extra.split(";", -1);

                    if (doctorData.length != 7) {
                        throw new ValidationException("Invalid doctor CSV data");
                    }

                    data.put("specialization", doctorData[0]);
                    data.put("departmentId", doctorData[1]);
                    data.put("consultationFee", doctorData[2]);
                    data.put("availableDays", doctorData[3]);
                    data.put("workStart", doctorData[4]);
                    data.put("workEnd", doctorData[5]);
                    data.put("maxPatientsPerDay", doctorData[6]);
                    break;

                case PHARMACIST:
                    data.put("licenseNo", extra);
                    break;

                case ACCOUNTANT:
                    break;

                default:
                    throw new ValidationException("Invalid worker role");
            }

            Worker worker = createWorker(role, data, id);

            worker.setActive(Boolean.parseBoolean(parts[11]));

            IdGenerator.register(id);

            return worker;

        }
        catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid worker CSV data");
        }
    }

    private String require(Map<String,String> data, String key)throws ValidationException {

        String value = data.get(key);

        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(key + " is required");
        }

        return value.trim();
    }
}
