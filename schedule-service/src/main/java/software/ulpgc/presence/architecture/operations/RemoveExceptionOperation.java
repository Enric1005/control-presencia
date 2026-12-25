package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.exception.SavedException;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.CenterDirectory;
import software.ulpgc.presence.architecture.ports.Clock;
import software.ulpgc.presence.architecture.ports.EmployeeDirectory;
import software.ulpgc.presence.architecture.ports.ExceptionStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

public class RemoveExceptionOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede borrar cambios de horario";
    public static final String notFoundReason = "Ese cambio de horario no existe";
    public static final String startedReason = "No se puede borrar un cambio de horario que ya ha empezado";
    private final ExceptionStore exceptions;
    private final EmployeeDirectory employees;
    private final CenterDirectory centers;
    private final Clock clock;

    public RemoveExceptionOperation(ExceptionStore exceptions, EmployeeDirectory employees, CenterDirectory centers, Clock clock) {
        this.exceptions = exceptions;
        this.employees = employees;
        this.centers = centers;
        this.clock = clock;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(managerReason);
        Optional<SavedException> saved = exceptions.find(input.pathParam("id"));
        if (saved.isEmpty()) return Output.notFound(notFoundReason);
        if (saved.get().hasStartedOn(todayFor(saved.get().exception().employeeId()))) return Output.conflict(startedReason);
        exceptions.remove(saved.get().id());
        return Output.noContent();
    }

    private LocalDate todayFor(String employeeId) {
        ZoneId zone = centers.zoneOf(employees.find(employeeId).orElseThrow().centerId());
        return clock.now().atZone(zone).toLocalDate();
    }
}
