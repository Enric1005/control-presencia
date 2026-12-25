package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.Employee;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.AccountDirectory;
import software.ulpgc.presence.architecture.ports.EmployeeStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Optional;

public class DeactivateEmployeeOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede dar de baja a un empleado";
    public static final String notFoundReason = "Ese empleado no existe";
    private final EmployeeStore employees;
    private final AccountDirectory accounts;

    public DeactivateEmployeeOperation(EmployeeStore employees, AccountDirectory accounts) {
        this.employees = employees;
        this.accounts = accounts;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(managerReason);
        Optional<Employee> employee = employees.find(input.pathParam("id"));
        if (employee.isEmpty()) return Output.notFound(notFoundReason);
        accounts.close(employee.get().accountId());
        employees.deactivate(employee.get().id());
        return Output.noContent();
    }
}
