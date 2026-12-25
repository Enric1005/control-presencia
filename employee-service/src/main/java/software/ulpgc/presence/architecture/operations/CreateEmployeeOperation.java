package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.AccountCreation;
import software.ulpgc.presence.architecture.model.Employee;
import software.ulpgc.presence.architecture.model.EmployeeRequest;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.AccountDirectory;
import software.ulpgc.presence.architecture.ports.CenterDirectory;
import software.ulpgc.presence.architecture.ports.EmployeeRequestDeserializer;
import software.ulpgc.presence.architecture.ports.EmployeeSerializer;
import software.ulpgc.presence.architecture.ports.EmployeeStore;
import software.ulpgc.presence.architecture.ports.IdGenerator;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Optional;

public class CreateEmployeeOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede crear empleados";
    public static final String missingReason = "Escribe el código, el nombre, el centro, el correo y la contraseña inicial del empleado";
    public static final String codeReason = "El código tiene que tener 6 cifras";
    public static final String nameReason = "Escribe un nombre de 100 caracteres como máximo";
    public static final String centerReason = "El centro no existe";
    public static final String codeTakenReason = "Ya hay un empleado con ese código";
    private final EmployeeRequestDeserializer deserializer;
    private final CenterDirectory centers;
    private final EmployeeStore employees;
    private final AccountDirectory accounts;
    private final IdGenerator idGenerator;
    private final EmployeeSerializer serializer;

    public CreateEmployeeOperation(EmployeeRequestDeserializer deserializer, CenterDirectory centers, EmployeeStore employees,
                                   AccountDirectory accounts, IdGenerator idGenerator, EmployeeSerializer serializer) {
        this.deserializer = deserializer;
        this.centers = centers;
        this.employees = employees;
        this.accounts = accounts;
        this.idGenerator = idGenerator;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(managerReason);
        Optional<EmployeeRequest> request = deserializer.deserialize(input.body());
        if (request.isEmpty()) return Output.badRequest(missingReason);
        if (!request.get().hasValidCode()) return Output.badRequest(codeReason);
        if (!request.get().hasValidName()) return Output.badRequest(nameReason);
        if (!centers.exists(request.get().centerId())) return Output.badRequest(centerReason);
        if (employees.hasCode(request.get().code())) return Output.conflict(codeTakenReason);
        return create(request.get());
    }

    private Output create(EmployeeRequest request) {
        String employeeId = idGenerator.generate();
        AccountCreation account = accounts.create(request.email(), request.password(), employeeId);
        if (account.accountId().isEmpty()) return Output.badRequest(account.rejection());
        return save(new Employee(employeeId, request.code(), request.name(), request.centerId(), account.accountId().get(), true));
    }

    private Output save(Employee employee) {
        if (!addOrCloseAccount(employee)) return Output.conflict(codeTakenReason);
        return Output.created(serializer.serialize(employee));
    }

    private boolean addOrCloseAccount(Employee employee) {
        boolean added = false;
        try {
            added = employees.add(employee);
            return added;
        } finally {
            if (!added) accounts.close(employee.accountId());
        }
    }
}
