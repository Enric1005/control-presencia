package software.ulpgc.presence.architecture.domain;

import software.ulpgc.presence.architecture.model.assignment.AssignedSchedule;
import software.ulpgc.presence.architecture.model.assignment.Assignment;
import software.ulpgc.presence.architecture.model.assignment.TeamMembership;
import software.ulpgc.presence.architecture.model.exception.ScheduleException;
import software.ulpgc.presence.architecture.model.guard.Guard;
import software.ulpgc.presence.architecture.model.schedule.Schedule;
import software.ulpgc.presence.architecture.model.workday.Workday;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public record EmployeeSchedule(WorkdayPlanner planner, List<Assignment> assignments, List<TeamMembership> memberships,
                               Map<String, Schedule> schedules, List<ScheduleException> exceptions, List<Guard> guards) {

    public EmployeeSchedule {
        assignments = List.copyOf(assignments);
        memberships = List.copyOf(memberships);
        schedules = Map.copyOf(schedules);
        exceptions = List.copyOf(exceptions);
        guards = List.copyOf(guards);
    }

    public List<Workday> between(LocalDate from, LocalDate to) {
        List<Workday> workdays = new ArrayList<>();
        for (LocalDate date = from; !date.isAfter(to); date = date.plusDays(1)) {
            workdays.add(on(date));
        }
        return workdays;
    }

    public Workday on(LocalDate date) {
        return planner.plan(date, assignedOn(date), exceptionOn(date), guards);
    }

    private Optional<AssignedSchedule> assignedOn(LocalDate date) {
        return personalAssignmentOn(date).or(() -> teamAssignmentOn(date)).map(this::withSchedule);
    }

    private AssignedSchedule withSchedule(Assignment assignment) {
        return new AssignedSchedule(schedules.get(assignment.scheduleId()), assignment.from());
    }

    private Optional<Assignment> personalAssignmentOn(LocalDate date) {
        return assignments.stream().filter(assignment -> assignment.employeeId().isPresent() && assignment.isActiveOn(date)).findFirst();
    }

    private Optional<Assignment> teamAssignmentOn(LocalDate date) {
        Optional<String> team = teamOn(date);
        if (team.isEmpty()) return Optional.empty();
        return assignments.stream().filter(assignment -> assignment.teamId().equals(team) && assignment.isActiveOn(date)).findFirst();
    }

    private Optional<String> teamOn(LocalDate date) {
        return memberships.stream().filter(membership -> membership.isActiveOn(date)).map(TeamMembership::teamId).findFirst();
    }

    private Optional<ScheduleException> exceptionOn(LocalDate date) {
        return exceptions.stream().filter(exception -> exception.appliesOn(date)).findFirst();
    }
}
