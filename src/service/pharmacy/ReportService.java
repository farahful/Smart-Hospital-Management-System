package service.pharmacy;

import exception.HospitalException;
import exception.ValidationException;
import io.FileHandler;
import pattern.decorator.IReport;
import pattern.decorator.TitledReportDecorator;
import pattern.decorator.TotalsReportDecorator;
import service.people.AuthService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportService {

    private static final String HOSPITAL_NAME = "Smart Hospital";
    private final Map<String, IReport> reports = new LinkedHashMap<>();    // keeps the order
    private final FileHandler fileHandler;
    private final AuthService auth;

    public ReportService(FileHandler fh, AuthService auth) {
        this.fileHandler = fh;
        this.auth = auth;
    }

    public void register(String name, IReport report) {
        reports.put(name, report);
    }

    public List<String> getAvailableReports() {
        return new ArrayList<>(reports.keySet());
    }

    public String generate(String name, LocalDate from, LocalDate to) throws HospitalException {
        IReport report = reports.get(name);
        if (report == null) {
            throw new ValidationException("Please choose a report");
        }
        String printedBy = (auth.getCurrentWorker() == null)
                ? "Unknown" : auth.getCurrentWorker().getFullName();

        IReport full = new TitledReportDecorator(
            
                new TotalsReportDecorator(report), HOSPITAL_NAME, printedBy);
        return full.generate(from, to);
    }

    public void export(String name, LocalDate from, LocalDate to, String path)
            throws HospitalException {
        fileHandler.writeText(path, generate(name, from, to));
    }
}
