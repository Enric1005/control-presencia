package software.ulpgc.presence.architecture.operations.support;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

public class RequestedDate {
    private static final int maxYear = 9999;

    private RequestedDate() {
    }

    public static Optional<LocalDate> in(String text) {
        try {
            return Optional.of(LocalDate.parse(text)).filter(date -> date.getYear() <= maxYear);
        } catch (DateTimeParseException exception) {
            return Optional.empty();
        }
    }
}
