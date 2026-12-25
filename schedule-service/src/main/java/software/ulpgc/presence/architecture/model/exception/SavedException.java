package software.ulpgc.presence.architecture.model.exception;

import java.time.LocalDate;

public record SavedException(String id, ScheduleException exception) {

    public boolean hasStartedOn(LocalDate today) {
        return !exception.from().isAfter(today);
    }
}
