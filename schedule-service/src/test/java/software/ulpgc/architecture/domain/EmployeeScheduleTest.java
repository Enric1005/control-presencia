package software.ulpgc.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.domain.EmployeeSchedule;
import software.ulpgc.presence.architecture.domain.WorkdayPlanner;
import software.ulpgc.presence.architecture.model.assignment.Assignment;
import software.ulpgc.presence.architecture.model.assignment.TeamMembership;
import software.ulpgc.presence.architecture.model.exception.ScheduleException;
import software.ulpgc.presence.architecture.model.guard.Guard;
import software.ulpgc.presence.architecture.model.schedule.ContinuousSchedule;
import software.ulpgc.presence.architecture.model.schedule.RotatingSchedule;
import software.ulpgc.presence.architecture.model.schedule.Schedule;
import software.ulpgc.presence.architecture.model.schedule.ShiftDay;
import software.ulpgc.presence.architecture.model.schedule.SplitSchedule;
import software.ulpgc.presence.architecture.model.workday.TimeSlot;
import software.ulpgc.presence.architecture.model.workday.Workday;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class EmployeeScheduleTest {
    private static final LocalDate firstOfMarch = LocalDate.of(2027, 3, 1);
    private static final LocalDate friday12 = LocalDate.of(2027, 3, 12);
    private static final LocalDate monday15 = LocalDate.of(2027, 3, 15);
    private static final LocalDate wednesday17 = LocalDate.of(2027, 3, 17);
    private static final Set<DayOfWeek> weekdays = EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY);
    private static final Map<String, Schedule> schedules = Map.of(
            "morning", new ContinuousSchedule(weekdays, slot(8, 15), false),
            "split", new SplitSchedule(weekdays, List.of(slot(12, 16), slot(20, 0)), false),
            "short", new ContinuousSchedule(weekdays, slot(9, 14), false),
            "shifts", new RotatingSchedule(List.of(ShiftDay.working(slot(7, 15)), ShiftDay.working(slot(23, 7)), ShiftDay.free()), true));
    private static final Assignment kitchen = Assignment.forTeam("morning", "kitchen", firstOfMarch, Optional.empty());
    private static final Assignment bar = Assignment.forTeam("split", "bar", firstOfMarch, Optional.empty());
    private static final Assignment onlyWednesday = Assignment.forEmployee("short", "ana", wednesday17, Optional.of(wednesday17));
    private static final List<TeamMembership> fromKitchenToBar = List.of(
            new TeamMembership("kitchen", firstOfMarch, Optional.of(monday15.minusDays(1))),
            new TeamMembership("bar", monday15, Optional.empty()));
    private final EmployeeSchedule ana = with(List.of(kitchen, bar, onlyWednesday), fromKitchenToBar, List.of(), List.of());

    @Test
    void eachDayUsesTheTeamOfThatDay() {
        assertThat(periods(ana.on(friday12))).containsExactly("12T08:00-12T15:00");
        assertThat(periods(ana.on(monday15))).containsExactly("15T12:00-15T16:00", "15T20:00-16T00:00");
    }

    @Test
    void thePersonalAssignmentWinsOverTheTeamOnlyOnItsDays() {
        assertThat(periods(ana.on(wednesday17))).containsExactly("17T09:00-17T14:00");
        assertThat(periods(ana.on(wednesday17.plusDays(1)))).containsExactly("18T12:00-18T16:00", "18T20:00-19T00:00");
    }

    @Test
    void theShiftsOfATeamStartOnTheFirstDayOfTheAssignment() {
        EmployeeSchedule nurse = with(List.of(Assignment.forTeam("shifts", "ward", friday12, Optional.empty())),
                List.of(new TeamMembership("ward", friday12.plusDays(1), Optional.empty())), List.of(), List.of());

        assertThat(periods(nurse.on(friday12))).isEmpty();
        assertThat(periods(nurse.on(friday12.plusDays(1)))).containsExactly("13T23:00-14T07:00");
        assertThat(periods(nurse.on(friday12.plusDays(2)))).isEmpty();
        assertThat(periods(nurse.on(friday12.plusDays(3)))).containsExactly("15T07:00-15T15:00");
    }

    @Test
    void withoutATeamOrAnAssignmentThereIsNoWork() {
        assertThat(periods(with(List.of(kitchen), List.of(), List.of(), List.of()).on(friday12))).isEmpty();
        assertThat(periods(with(List.of(), fromKitchenToBar, List.of(), List.of()).on(friday12))).isEmpty();
    }

    @Test
    void theExceptionOfThatDayAndTheGuardsCount() {
        ScheduleException dayOff = new ScheduleException("ana", friday12, friday12, "Viaje", List.of());
        ScheduleException otherHours = new ScheduleException("ana", monday15, monday15, "Turno", List.of(slot(10, 11)));
        Guard saturday = new Guard("ana", Instant.parse("2027-03-13T09:00:00Z"), Instant.parse("2027-03-14T09:00:00Z"));
        EmployeeSchedule changed = with(List.of(kitchen, bar), fromKitchenToBar, List.of(dayOff, otherHours), List.of(saturday));

        assertThat(periods(changed.on(friday12))).isEmpty();
        assertThat(periods(changed.on(friday12.plusDays(1)))).containsExactly("13T09:00-14T09:00");
        assertThat(periods(changed.on(monday15))).containsExactly("15T10:00-15T11:00");
    }

    @Test
    void givesAWorkdayForEachDayIncludingBoth() {
        assertThat(ana.between(friday12, monday15)).extracting(Workday::date)
                .containsExactly(friday12, friday12.plusDays(1), friday12.plusDays(2), monday15);
        assertThat(ana.between(friday12, friday12)).containsExactly(ana.on(friday12));
    }

    private static EmployeeSchedule with(List<Assignment> assignments, List<TeamMembership> memberships,
                                         List<ScheduleException> exceptions, List<Guard> guards) {
        WorkdayPlanner planner = new WorkdayPlanner(ZoneOffset.UTC, Set.of(), Optional.empty());
        return new EmployeeSchedule(planner, assignments, memberships, schedules, exceptions, guards);
    }

    private static List<String> periods(Workday workday) {
        return workday.slots().stream().map(slot -> dayAndHour(slot.startsAt()) + "-" + dayAndHour(slot.endsAt())).toList();
    }

    private static String dayAndHour(Instant instant) {
        return instant.toString().substring(8, 16);
    }

    private static TimeSlot slot(int start, int end) {
        return new TimeSlot(LocalTime.of(start, 0), LocalTime.of(end, 0));
    }
}
