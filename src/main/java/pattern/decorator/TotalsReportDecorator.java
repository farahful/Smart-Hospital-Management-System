package pattern.decorator;

import exception.ValidationException;

import java.time.LocalDate;

public class TotalsReportDecorator extends ReportDecorator {

    public TotalsReportDecorator(IReport wrapped) {
        super(wrapped);
    }

    @Override
    public String generate(LocalDate from, LocalDate to) throws ValidationException {
        String body = super.generate(from, to).stripTrailing();
        int lines = 0;
        String totals = "";
        for (String line : body.split("\n")) {
            if (!line.isBlank()) {
                lines++;
            }
            if (line.startsWith("Total")) {
                totals += " | " + line.strip();
            }
        }
        return body + "\n\nSummary: " + lines + " lines" + totals;
    }
}
