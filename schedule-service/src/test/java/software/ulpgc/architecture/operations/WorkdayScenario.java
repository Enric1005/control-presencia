package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.assignment.Assignment;
import software.ulpgc.presence.architecture.model.assignment.Employee;
import software.ulpgc.presence.architecture.model.assignment.SavedAssignment;
import software.ulpgc.presence.architecture.model.assignment.TeamMembership;
import software.ulpgc.presence.architecture.model.exception.SavedException;
import software.ulpgc.presence.architecture.model.exception.ScheduleException;
import software.ulpgc.presence.architecture.model.guard.Guard;
import software.ulpgc.presence.architecture.model.guard.SavedGuard;
import software.ulpgc.presence.architecture.model.schedule.ContinuousSchedule;
import software.ulpgc.presence.architecture.model.schedule.SavedSchedule;
import software.ulpgc.presence.architecture.model.schedule.Schedule;
import software.ulpgc.presence.architecture.model.workday.TimeSlot;
import software.ulpgc.presence.architecture.operations.support.EmployeeScheduleReader;
import software.ulpgc.presence.architecture.ports.AssignmentStore;
import software.ulpgc.presence.architecture.ports.EmployeeDirectory;
import software.ulpgc.presence.architecture.ports.ExceptionStore;
import software.ulpgc.presence.architecture.ports.GuardStore;
import software.ulpgc.presence.architecture.ports.ScheduleStore;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class WorkdayScenario {
    public static final LocalDate monday = LocalDate.of(2027, 3, 1);
    public static final LocalDate holiday = monday.plusDays(1);
    private static final Schedule everyDay = new ContinuousSchedule(
            EnumSet.allOf(DayOfWeek.class), new TimeSlot(LocalTime.of(8, 0), LocalTime.of(15, 0)), false);
    private final ScheduleStore schedules = new InMemoryScheduleStore();
    private final AssignmentStore assignments = new InMemoryAssignmentStore();
    private final ExceptionStore exceptions = new InMemoryExceptionStore();
    private final GuardStore guards = new InMemoryGuardStore();

    public WorkdayScenario() {
        schedules.add(new SavedSchedule("office", "Oficina", "{}"));
        assignments.add(new SavedAssignment("1", Assignment.forEmployee("office", "ana", monday, Optional.empty())));
        assignments.add(new SavedAssignment("2", Assignment.forTeam("office", "bar", monday, Optional.empty())));
        exceptions.add(new SavedException("3", new ScheduleException("luis", monday.plusDays(2), monday.plusDays(2), "Viaje", List.of())));
        guards.add(new SavedGuard("4", new Guard("eva", Instant.parse("2027-03-03T18:00:00Z"), Instant.parse("2027-03-03T20:00:00Z"))));
    }

    public EmployeeDirectory employees() {
        List<Employee> all = List.of(new Employee("ana", "office", true), new Employee("luis", "office", true),
                new Employee("eva", "office", true), new Employee("former", "office", false));
        Optional<LocalDate> lastDay = Optional.of(monday);
        return new FakeEmployeeDirectory(all, "bar", Map.of(
                "luis", List.of(new TeamMembership("bar", monday, Optional.empty())),
                "former", List.of(new TeamMembership("bar", monday, lastDay))));
    }

    public EmployeeScheduleReader reader() {
        return new EmployeeScheduleReader(schedules, data -> Optional.of(everyDay), assignments, exceptions, guards, employees(),
                new FakeCenterDirectory(Map.of("office", ZoneId.of("Atlantic/Canary")), Set.of(holiday)));
    }
}
