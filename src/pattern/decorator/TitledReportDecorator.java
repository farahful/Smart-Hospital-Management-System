package pattern.decorator;

import exception.ValidationException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TitledReportDecorator extends ReportDecorator {

    private final String hospitalName;
    private final String printedBy;

    public TitledReportDecorator(IReport wrapped, String hospitalName, String printedBy) {
        super(wrapped);
        this.hospitalName = hospitalName;
        this.printedBy = printedBy;
    }

    @Override
    public String generate(LocalDate from, LocalDate to) throws ValidationException {
        String body = super.generate(from, to);
        String now = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

        String header = hospitalName + "\n" + getTitle() + "\n"
                + "Period: " + from + " to " + to + "\n\n";
        String footer = "\n\nPrinted by " + printedBy + " on " + now;

        return header + body.stripTrailing() + footer;
    }
}
