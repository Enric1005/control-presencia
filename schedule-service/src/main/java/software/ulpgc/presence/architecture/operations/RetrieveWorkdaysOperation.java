package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.assignment.Employee;
import software.ulpgc.presence.architecture.model.workday.EmployeeWorkday;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.operations.support.EmployeeScheduleReader;
import software.ulpgc.presence.architecture.operations.support.RequestedDate;
import software.ulpgc.presence.architecture.ports.EmployeeDirectory;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.WorkdaySerializer;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class RetrieveWorkdaysOperation implements Operation {
    public static final String missingReason = "Elige un empleado";
    public static final String forbiddenReason = "Solo puedes ver tu propio horario";
    public static final String datesReason = "Escribe la primera y la última fecha, en ese orden";
    public static final String tooLongReason = "Elige un año como máximo";
    public static final String notFoundReason = "Ese empleado no existe";
    private final EmployeeDirectory employees;
    private final EmployeeScheduleReader reader;
    private final WorkdaySerializer serializer;

    public RetrieveWorkdaysOperation(EmployeeDirectory employees, EmployeeScheduleReader reader, WorkdaySerializer serializer) {
        this.employees = employees;
        this.reader = reader;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> employeeId = input.queryParam("employeeId");
        if (employeeId.isEmpty()) return Output.badRequest(missingReason);
        if (!Caller.of(input).canSee(employeeId.get())) return Output.forbidden(forbiddenReason);
        Optional<LocalDate> from = input.queryParam("from").flatMap(RequestedDate::in);
        Optional<LocalDate> to = input.queryParam("to").flatMap(RequestedDate::in);
        if (from.isEmpty() || to.isEmpty() || to.get().isBefore(from.get())) return Output.badRequest(datesReason);
        if (!to.get().isBefore(from.get().plusYears(1))) return Output.badRequest(tooLongReason);
        Optional<Employee> employee = employees.find(employeeId.get());
        if (employee.isEmpty()) return Output.notFound(notFoundReason);
        return Output.ok(serializer.serialize(workdaysOf(employee.get(), from.get(), to.get())));
    }

    private List<EmployeeWorkday> workdaysOf(Employee employee, LocalDate from, LocalDate to) {
        return reader.read(List.of(employee), from, to).get(employee.id()).between(from, to).stream()
                .map(workday -> new EmployeeWorkday(employee.id(), workday)).toList();
    }
}
