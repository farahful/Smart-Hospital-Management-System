package pattern.decorator;

import java.time.LocalDate;
import exception.ValidationException;

public interface IReport {
    String getTitle();

    String generate(LocalDate from, LocalDate to) throws ValidationException;
}