package software.ulpgc.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.domain.WorkdayPlanner;
import software.ulpgc.presence.architecture.model.assignment.AssignedSchedule;
import software.ulpgc.presence.architecture.model.exception.ScheduleException;
import software.ulpgc.presence.architecture.model.guard.Guard;
import software.ulpgc.presence.architecture.model.schedule.ContinuousSchedule;
import software.ulpgc.presence.architecture.model.schedule.RotatingSchedule;
import software.ulpgc.presence.architecture.model.schedule.ShiftDay;
import software.ulpgc.presence.architecture.model.workday.ExpectedSlot;
import software.ulpgc.presence.architecture.model.workday.TimeSlot;
import software.ulpgc.presence.architecture.model.workday.Workday;
import software.ulpgc.presence.architecture.model.workday.WorkdaySlot;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class WorkdayPlannerTest {
    private static final ZoneId canary = ZoneId.of("Atlantic/Canary");
    private static final String employee = "employee-1";
    private static final LocalDate monday = LocalDate.of(2027, 5, 3);
    private static final LocalDate saturday = LocalDate.of(2027, 5, 8);
    private static final TimeSlot officeHours = new TimeSlot(LocalTime.of(8, 0), LocalTime.of(15, 0));
    private static final TimeSlot morning = new TimeSlot(LocalTime.of(7, 0), LocalTime.of(15, 0));
    private static final TimeSlot afternoon = new TimeSlot(LocalTime.of(15, 0), LocalTime.of(23, 0));
    private static final Optional<AssignedSchedule> office = Optional.of(new AssignedSchedule(
            new ContinuousSchedule(EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY), officeHours, false), monday));
    private static final Optional<AssignedSchedule> hospital = Optional.of(new AssignedSchedule(
            new RotatingSchedule(List.of(ShiftDay.working(morning)), true), monday));
    private static final Guard weekendGuard = new Guard(employee,
            Instant.parse("2027-05-08T08:00:00Z"), Instant.parse("2027-05-09T08:00:00Z"));
    private final WorkdayPlanner planner = new WorkdayPlanner(canary, Set.of(), Optional.empty());
    private final WorkdayPlanner plannerWithMondayHoliday = new WorkdayPlanner(canary, Set.of(monday), Optional.empty());

    @Test
    void aNormalDayFollowsTheSchedule() {
        Workday workday = planner.plan(monday, office, Optional.empty(), List.of());
        assertThat(workday.date()).isEqualTo(monday);
        assertThat(periods(workday)).containsExactly(officeHours.expectedOn(monday, canary));
    }

    @Test
    void withoutAssignmentThereIsNothingToWork() {
        assertThat(periods(planner.plan(monday, Optional.empty(), Optional.empty(), List.of()))).isEmpty();
    }

    @Test
    void anExceptionWinsOverTheSchedule() {
        ScheduleException swap = new ScheduleException(employee, monday, monday, "Cambio de turno", List.of(afternoon));
        Workday workday = planner.plan(monday, office, Optional.of(swap), List.of());
        assertThat(periods(workday)).containsExactly(afternoon.expectedOn(monday, canary));
    }

    @Test
    void anExceptionWithoutSlotsIsADayOff() {
        ScheduleException holidays = new ScheduleException(employee, monday, monday.plusDays(4), "Vacaciones", List.of());
        assertThat(periods(planner.plan(monday, office, Optional.of(holidays), List.of()))).isEmpty();
    }

    @Test
    void anExceptionForOtherDaysIsIgnored() {
        ScheduleException holidays = new ScheduleException(employee, monday.plusDays(1), monday.plusDays(4), "Vacaciones", List.of());
        assertThat(periods(planner.plan(monday, office, Optional.of(holidays), List.of()))).hasSize(1);
    }

    @Test
    void anExceptionWinsOverAHoliday() {
        ScheduleException swap = new ScheduleException(employee, monday, monday, "Cambio de turno", List.of(afternoon));
        Workday workday = plannerWithMondayHoliday.plan(monday, office, Optional.of(swap), List.of());
        assertThat(periods(workday)).containsExactly(afternoon.expectedOn(monday, canary));
    }

    @Test
    void aHolidayIsFreeForSchedulesThatDoNotWorkOnHolidays() {
        assertThat(periods(plannerWithMondayHoliday.plan(monday, office, Optional.empty(), List.of()))).isEmpty();
    }

    @Test
    void aHolidayIsWorkedBySchedulesThatWorkOnHolidays() {
        Workday workday = plannerWithMondayHoliday.plan(monday, hospital, Optional.empty(), List.of());
        assertThat(periods(workday)).containsExactly(morning.expectedOn(monday, canary));
    }

    @Test
    void aGuardIsAddedWithoutAnySchedule() {
        Workday workday = planner.plan(saturday, Optional.empty(), Optional.empty(), List.of(weekendGuard));
        assertThat(periods(workday)).containsExactly(weekendGuard.slot());
    }

    @Test
    void aGuardReplacesTheSlotItOverlaps() {
        Workday workday = planner.plan(saturday, hospital, Optional.empty(), List.of(weekendGuard));
        assertThat(periods(workday)).containsExactly(weekendGuard.slot());
    }

    @Test
    void aGuardBelongsToTheDayItStartsOnInTheCenterZone() {
        Guard lateSaturday = new Guard(employee, Instant.parse("2027-05-08T22:30:00Z"), Instant.parse("2027-05-09T06:00:00Z"));
        assertThat(periods(planner.plan(saturday, Optional.empty(), Optional.empty(), List.of(lateSaturday)))).containsExactly(lateSaturday.slot());
        assertThat(periods(planner.plan(saturday.plusDays(1), Optional.empty(), Optional.empty(), List.of(lateSaturday)))).isEmpty();
    }

    @Test
    void aGuardThatDoesNotOverlapKeepsTheSlotsInOrder() {
        Guard evening = new Guard(employee, Instant.parse("2027-05-03T16:00:00Z"), Instant.parse("2027-05-03T20:00:00Z"));
        Workday workday = planner.plan(monday, office, Optional.empty(), List.of(evening));
        assertThat(periods(workday)).containsExactly(officeHours.expectedOn(monday, canary), evening.slot());
    }

    @Test
    void aGuardIsAddedEvenOnAHolidayWithAnExceptionDayOff() {
        ScheduleException holidays = new ScheduleException(employee, saturday, saturday, "Vacaciones", List.of());
        WorkdayPlanner saturdayHoliday = new WorkdayPlanner(canary, Set.of(saturday), Optional.empty());
        Workday workday = saturdayHoliday.plan(saturday, hospital, Optional.of(holidays), List.of(weekendGuard));
        assertThat(periods(workday)).containsExactly(weekendGuard.slot());
    }

    @Test
    void earlierSlotsComeFirst() {
        Guard dawn = new Guard(employee, Instant.parse("2027-05-03T01:00:00Z"), Instant.parse("2027-05-03T05:00:00Z"));
        List<ExpectedSlot> slots = periods(planner.plan(monday, office, Optional.empty(), List.of(dawn)));
        assertThat(slots).containsExactly(dawn.slot(), officeHours.expectedOn(monday, canary));
    }

    @Test
    void eachSlotCarriesItsAutomaticExit() {
        WorkdayPlanner closingAtFour = new WorkdayPlanner(canary, Set.of(), Optional.of(LocalTime.of(16, 0)));
        WorkdaySlot slot = closingAtFour.plan(monday, office, Optional.empty(), List.of()).slots().getFirst();
        assertThat(slot.exitAt()).isEqualTo(Instant.parse("2027-05-03T15:00:00Z"));
        assertThat(slot.closeAt()).isEqualTo(Instant.parse("2027-05-03T15:00:00Z"));
    }

    private List<ExpectedSlot> periods(Workday workday) {
        return workday.slots().stream().map(slot -> new ExpectedSlot(slot.startsAt(), slot.endsAt())).toList();
    }
}
