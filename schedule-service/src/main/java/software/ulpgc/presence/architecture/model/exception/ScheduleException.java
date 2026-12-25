package software.ulpgc.presence.architecture.model.exception;

import software.ulpgc.presence.architecture.model.workday.TimeSlot;

import java.time.LocalDate;
import java.util.List;

public record ScheduleException(String employeeId, LocalDate from, LocalDate to, String reason,
                                List<TimeSlot> slots) {
    public static final String endBeforeStartReason = "La fecha de fin no puede ser anterior a la de inicio";

    public ScheduleException{
        slots = List.copyOf(slots);
        if (to.isBefore(from)) throw new IllegalArgumentException(endBeforeStartReason);
    }

    public boolean appliesOn(LocalDate date){
        return !date.isAfter(to) && !date.isBefore(from);
    }

    public boolean overlaps(ScheduleException other){
        return appliesOn(other.from) || other.appliesOn(from);
    }

    public boolean isDayOff(){
        return slots.isEmpty();
    }
}
