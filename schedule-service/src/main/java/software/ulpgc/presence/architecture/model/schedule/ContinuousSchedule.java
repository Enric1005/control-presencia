package software.ulpgc.presence.architecture.model.schedule;

import software.ulpgc.presence.architecture.model.workday.TimeSlot;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public record ContinuousSchedule(Set<DayOfWeek> workingDays, TimeSlot slot, boolean worksOnHolidays) implements Schedule {

    public ContinuousSchedule {
        workingDays = Set.copyOf(workingDays);
    }

    @Override
    public List<TimeSlot> slotsOn(LocalDate date, LocalDate assignedFrom) {
        if (!workingDays.contains(date.getDayOfWeek())) return List.of();
        return List.of(slot);
    }
}
