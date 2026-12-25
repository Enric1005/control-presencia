package software.ulpgc.presence.architecture.model.schedule;

import software.ulpgc.presence.architecture.model.workday.TimeSlot;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public record RotatingSchedule(List<ShiftDay> cycle, boolean worksOnHolidays) implements Schedule {
    public static final String emptyCycleReason = "Un horario rotatorio necesita al menos un día en el ciclo";

    public RotatingSchedule {
        cycle = List.copyOf(cycle);
        if (cycle.isEmpty()) throw new IllegalArgumentException(emptyCycleReason);
    }

    @Override
    public List<TimeSlot> slotsOn(LocalDate date, LocalDate assignedFrom) {
        return cycle.get(positionInCycle(date, assignedFrom)).slots();
    }

    private int positionInCycle(LocalDate date, LocalDate assignedFrom) {
        return (int) Math.floorMod(daysBetween(assignedFrom, date), cycle.size());
    }

    private long daysBetween(LocalDate from, LocalDate to) {
        return ChronoUnit.DAYS.between(from, to);
    }
}