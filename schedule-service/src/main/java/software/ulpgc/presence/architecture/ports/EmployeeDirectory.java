package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.assignment.Employee;
import software.ulpgc.presence.architecture.model.assignment.TeamMembership;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface EmployeeDirectory {
    Optional<Employee> find(String employeeId);
    List<Employee> findAll();
    boolean hasTeam(String teamId);
    Map<String, List<TeamMembership>> membershipsBetween(LocalDate from, LocalDate to);
}
