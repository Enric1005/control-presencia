package software.ulpgc.presence.architecture.model.assignment;

import java.time.LocalDate;
import java.util.Optional;

public record Assignment(String scheduleId, Optional<String> employeeId, Optional<String> teamId, LocalDate from,
                        Optional<LocalDate> to) {

    public static final String endBeforeStartReason = "La fecha de fin no puede ser anterior a la de inicio";

    public Assignment {
        if (to.isPresent() && to.get().isBefore(from)) throw new IllegalArgumentException(endBeforeStartReason);
    }

    public static Assignment forEmployee(String scheduleId, String employeeId, LocalDate from, Optional<LocalDate> to){
        return new Assignment(scheduleId, Optional.of(employeeId), Optional.empty(), from, to);
    }

    public static Assignment forTeam(String scheduleId, String teamId, LocalDate from, Optional<LocalDate> to){
        return new Assignment(scheduleId, Optional.empty(), Optional.of(teamId), from, to);
    }

    public boolean isActiveOn(LocalDate date){
        return !date.isBefore(from) && (to.isEmpty() || !date.isAfter(to.get()));
    }

    public boolean overlaps(Assignment other){
        return isActiveOn(other.from) || other.isActiveOn(from);
    }
}
