package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.Employee;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.AccountDirectory;
import software.ulpgc.presence.architecture.ports.CenterDirectory;
import software.ulpgc.presence.architecture.ports.Clock;
import software.ulpgc.presence.architecture.ports.EmployeeStore;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.TeamMembershipStore;

import java.time.LocalDate;
import java.util.Optional;

public class DeactivateEmployeeOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede dar de baja a un empleado";
    public static final String notFoundReason = "Ese empleado no existe";
    private final EmployeeStore employees;
    private final AccountDirectory accounts;
    private final TeamMembershipStore memberships;
    private final CenterDirectory centers;
    private final Clock clock;

    public DeactivateEmployeeOperation(EmployeeStore employees, AccountDirectory accounts, TeamMembershipStore memberships,
                                       CenterDirectory centers, Clock clock) {
        this.employees = employees;
        this.accounts = accounts;
        this.memberships = memberships;
        this.centers = centers;
        this.clock = clock;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(managerReason);
        Optional<Employee> employee = employees.find(input.pathParam("id"));
        if (employee.isEmpty()) return Output.notFound(notFoundReason);
        deactivate(employee.get(), today(employee.get()));
        return Output.noContent();
    }

    private LocalDate today(Employee employee) {
        return clock.now().atZone(centers.zoneOf(employee.centerId())).toLocalDate();
    }

    private void deactivate(Employee employee, LocalDate lastDay) {
        accounts.close(employee.accountId());
        memberships.endAllOf(employee.id(), lastDay);
        employees.deactivate(employee.id());
    }
}
