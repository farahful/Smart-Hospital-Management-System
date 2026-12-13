package pattern.decorator;

import java.time.LocalDate;
import exception.ValidationException;

public abstract class ReportDecorator implements IReport {

    protected final IReport wrapped;    // the report inside

    protected ReportDecorator(IReport wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public String getTitle() {
        return wrapped.getTitle();
    }

    @Override
    public String generate(LocalDate from, LocalDate to) throws ValidationException {
        return wrapped.generate(from, to);
    }
}