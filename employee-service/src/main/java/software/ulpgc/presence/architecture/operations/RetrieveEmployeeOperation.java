package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.Employee;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.EmployeeSerializer;
import software.ulpgc.presence.architecture.ports.EmployeeStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Optional;

public class RetrieveEmployeeOperation implements Operation {
    public static final String forbiddenReason = "Solo puedes ver tus propios datos";
    public static final String notFoundReason = "Ese empleado no existe";
    private final EmployeeStore employees;
    private final EmployeeSerializer serializer;

    public RetrieveEmployeeOperation(EmployeeStore employees, EmployeeSerializer serializer) {
        this.employees = employees;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        String id = input.pathParam("id");
        if (!Caller.of(input).canSee(id)) return Output.forbidden(forbiddenReason);
        Optional<Employee> employee = employees.find(id);
        if (employee.isEmpty()) return Output.notFound(notFoundReason);
        return Output.ok(serializer.serialize(employee.get()));
    }
}
