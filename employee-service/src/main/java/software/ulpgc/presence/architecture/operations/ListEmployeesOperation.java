package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.EmployeeSerializer;
import software.ulpgc.presence.architecture.ports.EmployeeStore;
import software.ulpgc.presence.architecture.ports.Operation;

public class ListEmployeesOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede ver a todos los empleados";
    private final EmployeeStore employees;
    private final EmployeeSerializer serializer;

    public ListEmployeesOperation(EmployeeStore employees, EmployeeSerializer serializer) {
        this.employees = employees;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(managerReason);
        return Output.ok(serializer.serialize(employees.findAll()));
    }
}
