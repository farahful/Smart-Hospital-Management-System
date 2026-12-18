package pattern.decorator;

import exception.ValidationException;

import java.time.LocalDate;

public interface IReport {
    String getTitle();

    String generate(LocalDate from, LocalDate to) throws ValidationException;
}
