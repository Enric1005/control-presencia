package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.assignment.Employee;
import software.ulpgc.presence.architecture.model.assignment.TeamMembership;
import software.ulpgc.presence.architecture.ports.EmployeeDirectory;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public record FakeEmployeeDirectory(List<Employee> employees, String knownTeamId, Map<String, List<TeamMembership>> memberships)
        implements EmployeeDirectory {

    public FakeEmployeeDirectory(String knownEmployeeId, String knownTeamId) {
        this(List.of(new Employee(knownEmployeeId, "center-of-" + knownEmployeeId, true)), knownTeamId, Map.of());
    }

    @Override
    public Optional<Employee> find(String employeeId) {
        return employees.stream().filter(employee -> employee.id().equals(employeeId)).findFirst();
    }

    @Override
    public List<Employee> findAll() {
        return employees;
    }

    @Override
    public boolean hasTeam(String teamId) {
        return knownTeamId.equals(teamId);
    }

    @Override
    public Map<String, List<TeamMembership>> membershipsBetween(LocalDate from, LocalDate to) {
        return memberships;
    }
}
