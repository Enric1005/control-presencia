package software.ulpgc.presence.architecture.operations.support;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

public class RequestedDate {
    private static final int minYear = 1000;
    private static final int maxYear = 9999;

    private RequestedDate() {
    }

    public static Optional<LocalDate> in(String text) {
        try {
            return Optional.of(LocalDate.parse(text)).filter(RequestedDate::hasFourDigitYear);
        } catch (DateTimeParseException exception) {
            return Optional.empty();
        }
    }

    private static boolean hasFourDigitYear(LocalDate date) {
        return date.getYear() >= minYear && date.getYear() <= maxYear;
    }
}
