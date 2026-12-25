package software.ulpgc.presence.architecture.model.schedule;

import software.ulpgc.presence.architecture.model.TimeSlot;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;

public record SplitSchedule(Set<DayOfWeek> workingDays, List<TimeSlot> slots, boolean worksOnHolidays) implements Schedule {
    public static final String tooFewSlotsReason = "Un horario partido necesita al menos dos tramos";
    public static final String unorderedSlotsReason = "Los tramos de un horario partido deben ir en orden y sin pisarse";
    private static final int minimumSlots = 2;
    private static final LocalDate anyDay = LocalDate.of(2000, 1, 1);

    public SplitSchedule {
        workingDays = Set.copyOf(workingDays);
        slots = List.copyOf(slots);
        if (slots.size() < minimumSlots) throw new IllegalArgumentException(tooFewSlotsReason);
        if (!areInOrderWithoutOverlapping(slots)) throw new IllegalArgumentException(unorderedSlotsReason);
    }

    @Override
    public List<TimeSlot> slotsOn(LocalDate date, LocalDate assignedFrom) {
        if (!workingDays.contains(date.getDayOfWeek())) return List.of();
        return slots;
    }

    private static boolean areInOrderWithoutOverlapping(List<TimeSlot> slots) {
        for (int index = 1; index < slots.size(); index++) {
            if (startsBeforeEndOf(slots.get(index), slots.get(index - 1))) return false;
        }
        return true;
    }

    private static boolean startsBeforeEndOf(TimeSlot slot, TimeSlot previous) {
        return slot.expectedOn(anyDay, ZoneOffset.UTC).startsAt().isBefore(previous.expectedOn(anyDay, ZoneOffset.UTC).endsAt());
    }
}
