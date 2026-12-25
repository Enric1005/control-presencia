package software.ulpgc.presence.architecture.operations.support;

import software.ulpgc.presence.architecture.domain.EmployeeSchedule;
import software.ulpgc.presence.architecture.domain.WorkdayPlanner;
import software.ulpgc.presence.architecture.model.assignment.Assignment;
import software.ulpgc.presence.architecture.model.assignment.Employee;
import software.ulpgc.presence.architecture.model.assignment.SavedAssignment;
import software.ulpgc.presence.architecture.model.assignment.TeamMembership;
import software.ulpgc.presence.architecture.model.exception.SavedException;
import software.ulpgc.presence.architecture.model.exception.ScheduleException;
import software.ulpgc.presence.architecture.model.guard.Guard;
import software.ulpgc.presence.architecture.model.guard.SavedGuard;
import software.ulpgc.presence.architecture.model.schedule.SavedSchedule;
import software.ulpgc.presence.architecture.model.schedule.Schedule;
import software.ulpgc.presence.architecture.ports.AssignmentStore;
import software.ulpgc.presence.architecture.ports.CenterDirectory;
import software.ulpgc.presence.architecture.ports.EmployeeDirectory;
import software.ulpgc.presence.architecture.ports.ExceptionStore;
import software.ulpgc.presence.architecture.ports.GuardStore;
import software.ulpgc.presence.architecture.ports.ScheduleDeserializer;
import software.ulpgc.presence.architecture.ports.ScheduleStore;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EmployeeScheduleReader {
    private final ScheduleStore schedules;
    private final ScheduleDeserializer deserializer;
    private final AssignmentStore assignments;
    private final ExceptionStore exceptions;
    private final GuardStore guards;
    private final EmployeeDirectory employees;
    private final CenterDirectory centers;

    public EmployeeScheduleReader(ScheduleStore schedules, ScheduleDeserializer deserializer, AssignmentStore assignments,
                                  ExceptionStore exceptions, GuardStore guards, EmployeeDirectory employees, CenterDirectory centers) {
        this.schedules = schedules;
        this.deserializer = deserializer;
        this.assignments = assignments;
        this.exceptions = exceptions;
        this.guards = guards;
        this.employees = employees;
        this.centers = centers;
    }

    public Map<String, EmployeeSchedule> read(List<Employee> chosen, LocalDate from, LocalDate to) {
        Map<String, Schedule> known = knownSchedules();
        Map<String, List<TeamMembership>> memberships = employees.membershipsBetween(from, to);
        Map<String, WorkdayPlanner> planners = plannersOf(chosen, from, to);
        List<Assignment> assigned = assignments.findAll().stream().map(SavedAssignment::assignment).toList();
        List<ScheduleException> changes = exceptions.findAll().stream().map(SavedException::exception).toList();
        List<Guard> onGuard = guards.findAll().stream().map(SavedGuard::guard).toList();
        Map<String, EmployeeSchedule> result = new HashMap<>();
        for (Employee employee : chosen) {
            String id = employee.id();
            result.put(id, new EmployeeSchedule(planners.get(employee.centerId()), assignmentsFor(id, assigned),
                    memberships.getOrDefault(id, List.of()), known, exceptionsOf(id, changes), guardsOf(id, onGuard)));
        }
        return result;
    }

    private List<Assignment> assignmentsFor(String employeeId, List<Assignment> all) {
        return all.stream().filter(assignment -> assignment.employeeId().orElse(employeeId).equals(employeeId)).toList();
    }

    private List<ScheduleException> exceptionsOf(String employeeId, List<ScheduleException> all) {
        return all.stream().filter(exception -> exception.employeeId().equals(employeeId)).toList();
    }

    private List<Guard> guardsOf(String employeeId, List<Guard> all) {
        return all.stream().filter(guard -> guard.employeeId().equals(employeeId)).toList();
    }

    private Map<String, Schedule> knownSchedules() {
        Map<String, Schedule> known = new HashMap<>();
        for (SavedSchedule saved : schedules.findAll()) {
            known.put(saved.id(), deserializer.deserialize(saved.data()).orElseThrow());
        }
        return known;
    }

    private Map<String, WorkdayPlanner> plannersOf(List<Employee> chosen, LocalDate from, LocalDate to) {
        Map<String, WorkdayPlanner> planners = new HashMap<>();
        for (Employee employee : chosen) {
            planners.computeIfAbsent(employee.centerId(), center -> plannerOf(center, from, to));
        }
        return planners;
    }

    private WorkdayPlanner plannerOf(String centerId, LocalDate from, LocalDate to) {
        return new WorkdayPlanner(centers.zoneOf(centerId), centers.holidaysOf(centerId, from, to), centers.closingTimeOf(centerId));
    }
}
