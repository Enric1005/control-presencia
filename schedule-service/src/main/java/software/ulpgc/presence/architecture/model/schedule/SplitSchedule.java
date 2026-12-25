package software.ulpgc.presence.architecture.model.schedule;

import software.ulpgc.presence.architecture.model.workday.TimeSlot;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public record SplitSchedule(Set<DayOfWeek> workingDays, List<TimeSlot> slots, boolean worksOnHolidays) implements Schedule {
    public static final String tooFewSlotsReason = "Un horario partido necesita al menos dos tramos";
    public static final String unorderedSlotsReason = "Los tramos de un horario partido deben ir en orden y sin pisarse";
    private static final int minimumSlots = 2;

    public SplitSchedule {
        workingDays = Set.copyOf(workingDays);
        slots = List.copyOf(slots);
        if (slots.size() < minimumSlots) throw new IllegalArgumentException(tooFewSlotsReason);
        if (!TimeSlot.areInOrderWithoutOverlapping(slots)) throw new IllegalArgumentException(unorderedSlotsReason);
    }

    @Override
    public List<TimeSlot> slotsOn(LocalDate date, LocalDate assignedFrom) {
        if (!workingDays.contains(date.getDayOfWeek())) return List.of();
        return slots;
    }
}
