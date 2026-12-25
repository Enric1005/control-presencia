package software.ulpgc.presence.architecture.domain;

import software.ulpgc.presence.architecture.model.assignment.AssignedSchedule;
import software.ulpgc.presence.architecture.model.exception.ScheduleException;
import software.ulpgc.presence.architecture.model.guard.Guard;
import software.ulpgc.presence.architecture.model.workday.ExpectedSlot;
import software.ulpgc.presence.architecture.model.workday.TimeSlot;
import software.ulpgc.presence.architecture.model.workday.Workday;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public record WorkdayPlanner(ZoneId zone, Set<LocalDate> holidays, Optional<LocalTime> closingTime) {

    public WorkdayPlanner {
        holidays = Set.copyOf(holidays);
    }

    public Workday plan(LocalDate date, Optional<AssignedSchedule> assigned, Optional<ScheduleException> exception,
                        List<Guard> guards) {
        List<ExpectedSlot> expected = toExpected(date, usualSlots(date, assigned, exception));
        List<ExpectedSlot> ordered = withGuards(date, expected, guards);
        return new Workday(date, new ExitLimits(zone, closingTime).limit(ordered));
    }

    private List<TimeSlot> usualSlots(LocalDate date, Optional<AssignedSchedule> assigned,
                                      Optional<ScheduleException> exception) {
        if (exception.isPresent() && exception.get().appliesOn(date)) return exception.get().slots();
        if (isHolidayOff(date, assigned)) return List.of();
        return scheduleSlots(date, assigned);
    }

    private boolean isHolidayOff(LocalDate date, Optional<AssignedSchedule> assigned) {
        return holidays.contains(date) && !worksOnHolidays(assigned);
    }

    private boolean worksOnHolidays(Optional<AssignedSchedule> assigned) {
        return assigned.map(a -> a.schedule().worksOnHolidays()).orElse(false);
    }

    private List<TimeSlot> scheduleSlots(LocalDate date, Optional<AssignedSchedule> assigned) {
        if (assigned.isEmpty()) return List.of();
        return assigned.get().schedule().slotsOn(date, assigned.get().from());
    }

    private List<ExpectedSlot> toExpected(LocalDate date, List<TimeSlot> slots) {
        return slots.stream().map(slot -> slot.expectedOn(date, zone)).toList();
    }

    private List<ExpectedSlot> withGuards(LocalDate date, List<ExpectedSlot> slots, List<Guard> guards) {
        List<ExpectedSlot> guardSlots = guardsOn(date, guards);
        List<ExpectedSlot> result = new ArrayList<>(guardSlots);
        for (ExpectedSlot slot : slots) {
            if (!isCoveredBy(slot, guardSlots)) result.add(slot);
        }
        result.sort(Comparator.comparing(ExpectedSlot::startsAt));
        return result;
    }

    private List<ExpectedSlot> guardsOn(LocalDate date, List<Guard> guards) {
        return guards.stream().filter(guard -> startsOn(guard, date)).map(Guard::slot).toList();
    }

    private boolean startsOn(Guard guard, LocalDate date) {
        return guard.startsAt().atZone(zone).toLocalDate().equals(date);
    }

    private boolean isCoveredBy(ExpectedSlot slot, List<ExpectedSlot> guardSlots) {
        return guardSlots.stream().anyMatch(slot::overlaps);
    }
}
